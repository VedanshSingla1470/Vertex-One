package com.vertexone.prod.finance.invoice.dto.response;

import com.vertexone.prod.finance.invoice.entity.VendorInvoice;
import com.vertexone.prod.finance.invoice.enums.VendorInvoiceStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record VendorInvoiceResponse(

        UUID id,

        UUID vendorId,
        String vendorName,

        UUID purchaseOrderId,
        String purchaseOrderNumber,

        String invoiceNumber,

        LocalDate invoiceDate,
        LocalDate dueDate,

        String currencyCode,

        BigDecimal subtotal,
        BigDecimal taxTotal,
        BigDecimal grandTotal,

        VendorInvoiceStatus status,

        String notes,

        Instant submittedAt,
        Instant approvedAt,

        String rejectionReason,

        Instant createdAt,

        List<VendorInvoiceItemResponse> items

) {

    public static VendorInvoiceResponse from(VendorInvoice invoice) {

        return new VendorInvoiceResponse(
                invoice.getId(),

                invoice.getVendor().getId(),
                invoice.getVendor().getName(),

                invoice.getPurchaseOrder().getId(),
                invoice.getPurchaseOrder().getPurchaseOrderNumber(),

                invoice.getInvoiceNumber(),

                invoice.getInvoiceDate(),
                invoice.getDueDate(),

                invoice.getCurrencyCode(),

                invoice.getSubtotal(),
                invoice.getTaxTotal(),
                invoice.getGrandTotal(),

                invoice.getStatus(),

                invoice.getNotes(),

                invoice.getSubmittedAt(),
                invoice.getApprovedAt(),

                invoice.getRejectionReason(),

                invoice.getCreatedAt(),

                invoice.getItems()
                        .stream()
                        .map(VendorInvoiceItemResponse::from)
                        .toList()
        );
    }
}