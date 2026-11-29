package com.vertexone.prod.finance.reporting.dto.response;

import java.math.BigDecimal;

public record MonthlyFinanceReportResponse(
        String month,
        BigDecimal paymentsMade,
        BigDecimal approvedExpenses
) {
}