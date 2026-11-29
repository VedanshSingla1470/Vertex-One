package com.vertexone.prod.finance.expense.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateExpenseRequest(

        @NotBlank
        @Size(max = 60)
        String expenseNumber,

        @NotBlank
        @Size(max = 100)
        String category,

        @NotBlank
        @Size(max = 1000)
        String description,

        @NotNull
        @DecimalMin("0.0001")
        @Digits(integer = 15, fraction = 4)
        BigDecimal amount,

        @NotBlank
        @Pattern(regexp = "^[A-Za-z]{3}$")
        String currencyCode,

        @NotNull
        @PastOrPresent
        LocalDate expenseDate,

        @Size(max = 40)
        String paymentMethod,

        @Size(max = 150)
        String referenceNumber,

        @Size(max = 2048)
        String receiptUrl,

        @Size(max = 5000)
        String notes

) {
}