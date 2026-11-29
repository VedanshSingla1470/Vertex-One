package com.vertexone.prod.finance.reporting.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record FinanceDashboardResponse(
        UUID organizationId,
        String currencyCode,
        BigDecimal approvedInvoiceTotal,
        BigDecimal paymentsMade,
        BigDecimal outstandingPayables,
        BigDecimal approvedExpenseTotal,
        long approvedInvoiceCount,
        long approvedExpenseCount
) {
}