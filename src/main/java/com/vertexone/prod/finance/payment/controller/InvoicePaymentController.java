package com.vertexone.prod.finance.payment.controller;

import com.vertexone.prod.finance.payment.dto.request.RecordInvoicePaymentRequest;
import com.vertexone.prod.finance.payment.dto.response.InvoicePaymentResponse;
import com.vertexone.prod.finance.payment.dto.response.InvoicePaymentSummaryResponse;
import com.vertexone.prod.finance.payment.service.InvoicePaymentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping(
        "/api/v1/organizations/{organizationId}/invoices/{invoiceId}/payments"
)
public class InvoicePaymentController {

    private final InvoicePaymentService paymentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InvoicePaymentResponse recordPayment(
            @PathVariable UUID organizationId,
            @PathVariable UUID invoiceId,
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody RecordInvoicePaymentRequest request
    ) {
        return paymentService.recordPayment(
                organizationId,
                invoiceId,
                principal.getUsername(),
                request
        );
    }

    @GetMapping
    public List<InvoicePaymentResponse> findPayments(
            @PathVariable UUID organizationId,
            @PathVariable UUID invoiceId,
            @AuthenticationPrincipal UserDetails principal
    ) {
        return paymentService.findPayments(
                organizationId,
                invoiceId,
                principal.getUsername()
        );
    }

    @GetMapping("/summary")
    public InvoicePaymentSummaryResponse getPaymentSummary(
            @PathVariable UUID organizationId,
            @PathVariable UUID invoiceId,
            @AuthenticationPrincipal UserDetails principal
    ) {
        return paymentService.getPaymentSummary(
                organizationId,
                invoiceId,
                principal.getUsername()
        );
    }
}