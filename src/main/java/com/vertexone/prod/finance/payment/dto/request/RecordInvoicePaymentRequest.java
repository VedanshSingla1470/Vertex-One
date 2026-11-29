package com.vertexone.prod.finance.payment.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RecordInvoicePaymentRequest(

        @NotNull
        @DecimalMin(value = "0.0001")
        @DecimalMax(value = "999999999999999.9999")
        @Digits(integer = 15, fraction = 4)
        BigDecimal amount,

        @NotNull
        LocalDate paymentDate,

        @Size(max = 150)
        String paymentReference,

        @NotBlank
        @Size(max = 40)
        String paymentMethod,

        @Size(max = 2000)
        String notes

) {
}