package com.vertexone.prod.finance.invoice.repository;

import com.vertexone.prod.finance.invoice.entity.VendorInvoiceItem;
import com.vertexone.prod.finance.invoice.enums.VendorInvoiceStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface VendorInvoiceItemRepository
        extends JpaRepository<VendorInvoiceItem, UUID> {

    List<VendorInvoiceItem> findByInvoiceId(UUID invoiceId);

    @Query("""
            SELECT COALESCE(SUM(item.invoicedQuantity), 0)
            FROM VendorInvoiceItem item
            WHERE item.purchaseOrderItem.id = :purchaseOrderItemId
              AND item.invoice.organization.id = :organizationId
              AND item.invoice.status IN :statuses
              AND item.invoice.id <> :excludedInvoiceId
            """)
    BigDecimal sumCommittedQuantity(
            @Param("organizationId") UUID organizationId,
            @Param("purchaseOrderItemId") UUID purchaseOrderItemId,
            @Param("statuses") List<VendorInvoiceStatus> statuses,
            @Param("excludedInvoiceId") UUID excludedInvoiceId
    );
}