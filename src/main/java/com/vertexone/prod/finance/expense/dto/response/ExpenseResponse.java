package com.vertexone.prod.finance.expense.dto.response;

import com.vertexone.prod.finance.expense.entity.Expense;
import com.vertexone.prod.finance.expense.enums.ExpenseStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ExpenseResponse(
        UUID id,
        UUID organizationId,
        String expenseNumber,
        String category,
        String description,
        BigDecimal amount,
        String currencyCode,
        LocalDate expenseDate,
        String paymentMethod,
        String referenceNumber,
        String receiptUrl,
        String notes,
        ExpenseStatus status,
        UUID createdByUserId,
        UUID approvedByUserId,
        Instant approvedAt,
        String rejectionReason,
        Instant createdAt,
        Instant updatedAt
) {

    public static ExpenseResponse from(Expense expense) {
        return new ExpenseResponse(
                expense.getId(),
                expense.getOrganization().getId(),
                expense.getExpenseNumber(),
                expense.getCategory(),
                expense.getDescription(),
                expense.getAmount(),
                expense.getCurrencyCode(),
                expense.getExpenseDate(),
                expense.getPaymentMethod(),
                expense.getReferenceNumber(),
                expense.getReceiptUrl(),
                expense.getNotes(),
                expense.getStatus(),
                expense.getCreatedBy().getId(),
                expense.getApprovedBy() == null
                        ? null
                        : expense.getApprovedBy().getId(),
                expense.getApprovedAt(),
                expense.getRejectionReason(),
                expense.getCreatedAt(),
                expense.getUpdatedAt()
        );
    }
}