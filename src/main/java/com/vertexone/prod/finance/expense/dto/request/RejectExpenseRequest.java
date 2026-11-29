package com.vertexone.prod.finance.expense.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectExpenseRequest(

        @NotBlank
        @Size(max = 1000)
        String reason

) {
}