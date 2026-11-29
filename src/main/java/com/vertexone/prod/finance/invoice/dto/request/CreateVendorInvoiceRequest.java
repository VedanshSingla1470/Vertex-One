package com.vertexone.prod.finance.invoice.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record CreateVendorInvoiceRequest(

        @NotNull
        UUID purchaseOrderId,

        @NotBlank
        @Size(max = 100)
        String invoiceNumber,

        @NotNull
        LocalDate invoiceDate,

        LocalDate dueDate,

        @Pattern(regexp = "^[A-Z]{3}$")
        String currencyCode,

        @Size(max = 5000)
        String notes,

        @NotEmpty
        List<@Valid VendorInvoiceItemRequest> items

) {
}