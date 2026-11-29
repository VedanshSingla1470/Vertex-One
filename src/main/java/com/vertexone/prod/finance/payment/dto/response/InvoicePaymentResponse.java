package com.vertexone.prod.finance.payment.dto.response;

import com.vertexone.prod.finance.payment.entity.InvoicePayment;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record InvoicePaymentResponse(
        UUID id,
        UUID invoiceId,
        String paymentReference,
        LocalDate paymentDate,
        BigDecimal amount,
        String currencyCode,
        String paymentMethod,
        String notes,
        UUID recordedByUserId,
        Instant createdAt
) {

    public static InvoicePaymentResponse from(InvoicePayment payment) {
        return new InvoicePaymentResponse(
                payment.getId(),
                payment.getInvoice().getId(),
                payment.getPaymentReference(),
                payment.getPaymentDate(),
                payment.getAmount(),
                payment.getCurrencyCode(),
                payment.getPaymentMethod(),
                payment.getNotes(),
                payment.getRecordedBy().getId(),
                payment.getCreatedAt()
        );
    }
}