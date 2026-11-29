package com.vertexone.prod.finance.invoice.dto.response;

import com.vertexone.prod.finance.invoice.entity.VendorInvoiceItem;

import java.math.BigDecimal;
import java.util.UUID;

public record VendorInvoiceItemResponse(

        UUID id,
        UUID purchaseOrderItemId,
        UUID productId,
        String productName,

        BigDecimal invoicedQuantity,
        BigDecimal unitPrice,
        BigDecimal taxRate,

        BigDecimal lineSubtotal,
        BigDecimal taxAmount,
        BigDecimal lineTotal,

        String notes

) {

    public static VendorInvoiceItemResponse from(VendorInvoiceItem item) {

        return new VendorInvoiceItemResponse(
                item.getId(),
                item.getPurchaseOrderItem().getId(),
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getInvoicedQuantity(),
                item.getUnitPrice(),
                item.getTaxRate(),
                item.getLineSubtotal(),
                item.getTaxAmount(),
                item.getLineTotal(),
                item.getNotes()
        );
    }
}