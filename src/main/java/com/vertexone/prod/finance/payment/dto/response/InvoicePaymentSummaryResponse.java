package com.vertexone.prod.finance.payment.dto.response;

import com.vertexone.prod.finance.invoice.entity.VendorInvoice;
import com.vertexone.prod.finance.payment.enums.InvoicePaymentStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record InvoicePaymentSummaryResponse(
        UUID invoiceId,
        String invoiceNumber,
        String currencyCode,
        BigDecimal invoiceTotal,
        BigDecimal totalPaid,
        BigDecimal outstandingAmount,
        InvoicePaymentStatus paymentStatus,
        long paymentCount
) {

    public static InvoicePaymentSummaryResponse from(
            VendorInvoice invoice,
            BigDecimal totalPaid,
            long paymentCount
    ) {
        BigDecimal invoiceTotal = invoice.getGrandTotal();

        BigDecimal outstanding = invoiceTotal
                .subtract(totalPaid)
                .max(BigDecimal.ZERO);

        InvoicePaymentStatus status;

        if (totalPaid.compareTo(BigDecimal.ZERO) == 0) {
            status = InvoicePaymentStatus.UNPAID;
        } else if (totalPaid.compareTo(invoiceTotal) >= 0) {
            status = InvoicePaymentStatus.PAID;
        } else {
            status = InvoicePaymentStatus.PARTIALLY_PAID;
        }

        return new InvoicePaymentSummaryResponse(
                invoice.getId(),
                invoice.getInvoiceNumber(),
                invoice.getCurrencyCode(),
                invoiceTotal,
                totalPaid,
                outstanding,
                status,
                paymentCount
        );
    }
}