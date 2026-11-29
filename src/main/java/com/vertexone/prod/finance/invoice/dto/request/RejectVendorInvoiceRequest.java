package com.vertexone.prod.finance.invoice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectVendorInvoiceRequest(

        @NotBlank
        @Size(max = 1000)
        String reason

) {
}