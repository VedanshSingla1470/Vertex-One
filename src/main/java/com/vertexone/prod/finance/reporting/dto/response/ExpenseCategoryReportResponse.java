package com.vertexone.prod.finance.reporting.dto.response;

import java.math.BigDecimal;

public record ExpenseCategoryReportResponse(
        String category,
        BigDecimal totalAmount,
        long expenseCount
) {
}