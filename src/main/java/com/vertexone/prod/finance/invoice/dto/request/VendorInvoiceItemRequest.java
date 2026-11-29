package com.vertexone.prod.finance.invoice.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record VendorInvoiceItemRequest(

        @NotNull
        UUID purchaseOrderItemId,

        @NotNull
        @DecimalMin("0.0001")
        BigDecimal invoicedQuantity,

        @NotNull
        @DecimalMin("0.0")
        BigDecimal unitPrice,

        @NotNull
        @DecimalMin("0.0")
        BigDecimal taxRate,

        @Size(max = 1000)
        String notes

) {
}