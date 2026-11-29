package com.vertexone.prod.finance.invoice.repository;

import com.vertexone.prod.finance.invoice.entity.VendorInvoice;
import com.vertexone.prod.finance.invoice.enums.VendorInvoiceStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VendorInvoiceRepository
        extends JpaRepository<VendorInvoice, UUID> {

    List<VendorInvoice> findByOrganizationIdOrderByCreatedAtDesc(
            UUID organizationId
    );

    List<VendorInvoice> findByOrganizationIdAndStatusOrderByCreatedAtDesc(
            UUID organizationId,
            VendorInvoiceStatus status
    );

    Optional<VendorInvoice> findByIdAndOrganizationId(
            UUID id,
            UUID organizationId
    );

    boolean existsByOrganizationIdAndVendorIdAndInvoiceNumber(
            UUID organizationId,
            UUID vendorId,
            String invoiceNumber
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT invoice
            FROM VendorInvoice invoice
            WHERE invoice.id = :invoiceId
              AND invoice.organization.id = :organizationId
            """)
    Optional<VendorInvoice> findByIdAndOrganizationIdForUpdate(
            @Param("invoiceId") UUID invoiceId,
            @Param("organizationId") UUID organizationId
    );
}