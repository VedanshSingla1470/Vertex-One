package com.vertexone.prod.finance.invoice.controller;

import com.vertexone.prod.finance.invoice.dto.request.CreateVendorInvoiceRequest;
import com.vertexone.prod.finance.invoice.dto.request.RejectVendorInvoiceRequest;

import com.vertexone.prod.finance.invoice.dto.response.VendorInvoiceResponse;

import com.vertexone.prod.finance.invoice.enums.VendorInvoiceStatus;

import com.vertexone.prod.finance.invoice.service.VendorInvoiceService;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/invoices")
public class VendorInvoiceController {

    private final VendorInvoiceService invoiceService;

    public VendorInvoiceController(VendorInvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @PostMapping
    public VendorInvoiceResponse create(
            @PathVariable UUID organizationId,
            @Valid @RequestBody CreateVendorInvoiceRequest request,
            @AuthenticationPrincipal UserDetails principal) {

        return invoiceService.create(
                organizationId,
                principal.getUsername(),
                request
        );
    }

    @GetMapping
    public List<VendorInvoiceResponse> findAll(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) VendorInvoiceStatus status,
            @AuthenticationPrincipal UserDetails principal) {

        return invoiceService.findAll(
                organizationId,
                principal.getUsername(),
                status
        );
    }

    @GetMapping("/{invoiceId}")
    public VendorInvoiceResponse findById(
            @PathVariable UUID organizationId,
            @PathVariable UUID invoiceId,
            @AuthenticationPrincipal UserDetails principal) {

        return invoiceService.findById(
                organizationId,
                invoiceId,
                principal.getUsername()
        );
    }

    @PostMapping("/{invoiceId}/submit")
    public VendorInvoiceResponse submit(
            @PathVariable UUID organizationId,
            @PathVariable UUID invoiceId,
            @AuthenticationPrincipal UserDetails principal) {

        return invoiceService.submit(
                organizationId,
                invoiceId,
                principal.getUsername()
        );
    }

    @PostMapping("/{invoiceId}/approve")
    public VendorInvoiceResponse approve(
            @PathVariable UUID organizationId,
            @PathVariable UUID invoiceId,
            @AuthenticationPrincipal UserDetails principal) {

        return invoiceService.approve(
                organizationId,
                invoiceId,
                principal.getUsername()
        );
    }

    @PostMapping("/{invoiceId}/reject")
    public VendorInvoiceResponse reject(
            @PathVariable UUID organizationId,
            @PathVariable UUID invoiceId,
            @Valid @RequestBody RejectVendorInvoiceRequest request,
            @AuthenticationPrincipal UserDetails principal) {

        return invoiceService.reject(
                organizationId,
                invoiceId,
                principal.getUsername(),
                request
        );
    }

    @PostMapping("/{invoiceId}/cancel")
    public VendorInvoiceResponse cancel(
            @PathVariable UUID organizationId,
            @PathVariable UUID invoiceId,
            @AuthenticationPrincipal UserDetails principal) {

        return invoiceService.cancel(
                organizationId,
                invoiceId,
                principal.getUsername()
        );
    }
}