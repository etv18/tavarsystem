package com.tavarlabs.tavarsystem.service.impl;

import com.tavarlabs.tavarsystem.dtos.invoice.*;
import com.tavarlabs.tavarsystem.entity.Customer;
import com.tavarlabs.tavarsystem.entity.InvoiceHeader;
import com.tavarlabs.tavarsystem.entity.InvoiceLine;
import com.tavarlabs.tavarsystem.entity.Item;
import com.tavarlabs.tavarsystem.enums.EcfStatus;
import com.tavarlabs.tavarsystem.enums.PaymentStatus;
import com.tavarlabs.tavarsystem.mappers.InvoiceHeaderMapper;
import com.tavarlabs.tavarsystem.repository.*;
import com.tavarlabs.tavarsystem.service.InvoiceService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InvoiceServiceImpl implements InvoiceService {
    private final InvoiceHeaderRepository invHeaderRepo;
    private final InvoiceLineRepository invLineRepo;
    private final CustomerRepository customerRepo;
    private final ItemRepository itemRepo;
    private final UserRepository tempUserRepo;

    private final InvoiceHeaderMapper invHeaderMapper;

    private List<InvoiceLineAmounts> AUX_GLOBAL_LINE_AMOUNTS;

    @Override
    public InvoiceResponse createInvoice(CreateInvoiceRequest request) {
        InvoiceHeader invoiceHeader;

        invoiceHeader = InvoiceHeader.builder()
                .code(invCodeGenerator(invHeaderRepo.count())) // internal invoice code
                .customer(findCustomerByPublicId(request.customerPublicId()))
                .user(
                        tempUserRepo.findById(1L).orElseThrow(() -> new EntityNotFoundException("User not found, on invoice creation."))
                ) // TODO: Get from the app security context holder
                .ncf("") // TODO: Add a placeholder sequence for now
                .ncfType(request.ncfType())
                .ecfStatus(EcfStatus.PENDING)

                // -- Billing amounts --
                .subtotal(BigDecimal.ZERO)
                .totalItbis(BigDecimal.ZERO)
                .totalExempt(BigDecimal.ZERO)
                .totalDiscount(BigDecimal.ZERO)
                .totalAmount(BigDecimal.ZERO)
                // -- Billing amounts --

                .currency("DOP") // DEFAULT FOR NOW
                .paymentStatus(PaymentStatus.PENDING)
                .build();

        List<UUID> itemPublicIds = getItemsPublicIdFromLines(request.lines());
        List<Item> items = itemRepo.findAllUndeletedByPublicIds(itemPublicIds);
        List<InvoiceLine> lines = createInvoiceLines(items, request.lines(), invoiceHeader);

        invoiceHeader.setLines(lines);

        InvoiceHeaderTotals headerTotals = calculateHeaderTotals(lines);

        invoiceHeader.setSubtotal(headerTotals.subtotal());
        invoiceHeader.setTotalItbis(headerTotals.totalTax());
        invoiceHeader.setTotalExempt(headerTotals.totalExempt());
        invoiceHeader.setTotalDiscount(headerTotals.totalDiscount());
        invoiceHeader.setTotalAmount(headerTotals.totalAmount());

        // TODO: Create logic for when a bill is paid in full "de contado" or "credito"
        invoiceHeader.setPaymentStatus(PaymentStatus.PAID);

        //TODO: Create payment record in db (maybe build a payment service and take it from there)

        return invHeaderMapper.toInvoiceResponse(invoiceHeader);
    }

    private String invCodeGenerator(long sequence){
        return "%06d".formatted(sequence);
    }

    private Customer findCustomerByPublicId(UUID publicId){
        return customerRepo.findUndeletedCustomerByPublicId(publicId).orElseThrow(
                () -> new EntityNotFoundException("This client either was deleted or is not active. Puid: " + publicId)
        );
    }

    private List<UUID> getItemsPublicIdFromLines(List<CreateInvoiceLineRequest> lines){
        return lines.stream()
                .map(line -> line.itemPublicId())
                .toList();
    }

    private List<InvoiceLine> createInvoiceLines(
            List<Item> items,
            List<CreateInvoiceLineRequest> linesReq,
            InvoiceHeader invoiceHeader
    ){
        AUX_GLOBAL_LINE_AMOUNTS = new ArrayList<>();
        List<InvoiceLine> lines = new ArrayList<>();

        int i = 0;
        for(CreateInvoiceLineRequest lineReq : linesReq){
            Item item = items.get(i);
            InvoiceLine line = InvoiceLine.builder()
                    .invoiceHeader(invoiceHeader)
                    .item(item)
                    .quantity(lineReq.quantity())
                    .unitPrice(item.getUnitPrice())
                    .discountRate(lineReq.discountRate()) //TODO: Add discount validation and logic
                    .taxType(item.getTaxType())
                    .build();

            InvoiceLineAmounts lineAmounts = calculateLine(lineReq, item);
            AUX_GLOBAL_LINE_AMOUNTS.add(lineAmounts);

            line.setLineSubTotal(lineAmounts.gross());
            line.setDiscountAmount(lineAmounts.discountAmount());
            line.setLineItbis(lineAmounts.taxAmount());
            line.setLineTotal(lineAmounts.total());

            lines.add(line);

            i++; // Must be always at the bottom of the loop
        }
        return lines;
    }

    private InvoiceLineAmounts calculateLine(CreateInvoiceLineRequest lineReq, Item item) {
        // set up for better readability on calculation
        BigDecimal discountAmount = lineReq.discountRate().multiply(item.getUnitPrice());
        BigDecimal unitPrice = item.getUnitPrice();
        BigDecimal taxRate = item.getTaxType().getRate();

        /*
        * Process of calculation
        * 1. gross: Gross amount
        * 2. taxable: Calculate the portion of the gross amount which will be applicable for taxes after discount
        * 3. taxAmount: Amount which will be the tax total.
        * */

        // calculation
        BigDecimal gross = unitPrice.multiply(lineReq.quantity());
        BigDecimal taxable = gross.subtract(discountAmount).setScale(2, RoundingMode.HALF_UP); //TODO: Add discount validation and logic
        BigDecimal taxAmount = taxable.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);

        return new InvoiceLineAmounts(gross, discountAmount, taxable, taxAmount, taxable.add(taxAmount));
    }

    private InvoiceHeaderTotals calculateHeaderTotals(List<InvoiceLine> lines){

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal totalTax = BigDecimal.ZERO;
        BigDecimal totalExempt = BigDecimal.ZERO;
        BigDecimal totalDiscount = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;

        for(InvoiceLine line : lines){
            subtotal      = subtotal.add(line.getLineSubTotal());
            totalTax      = totalTax.add(line.getLineItbis());
            totalExempt   = totalExempt.add(BigDecimal.ZERO); // TODO: Develop a way to calculate the total sum of items with no taxes applied
            totalDiscount = totalDiscount.add(line.getDiscountAmount());
            totalAmount         = totalAmount.add(line.getLineTotal());
        }
        return new InvoiceHeaderTotals(subtotal, totalTax, totalExempt, totalDiscount, totalAmount);
    }

}
