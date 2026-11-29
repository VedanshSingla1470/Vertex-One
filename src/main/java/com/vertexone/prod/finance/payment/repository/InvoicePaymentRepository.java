package com.vertexone.prod.finance.payment.repository;

import com.vertexone.prod.finance.payment.entity.InvoicePayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.vertexone.prod.finance.invoice.enums.VendorInvoiceStatus;
import java.time.LocalDate;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface InvoicePaymentRepository
        extends JpaRepository<InvoicePayment, UUID> {

    List<InvoicePayment>
    findAllByOrganizationIdAndInvoiceIdOrderByPaymentDateDescCreatedAtDesc(
            UUID organizationId,
            UUID invoiceId
    );

    @Query("""
            SELECT COALESCE(SUM(p.amount), 0)
            FROM InvoicePayment p
            WHERE p.organization.id = :organizationId
              AND p.invoice.id = :invoiceId
            """)
    BigDecimal calculateTotalPaid(
            @Param("organizationId") UUID organizationId,
            @Param("invoiceId") UUID invoiceId
    );

    long countByOrganizationIdAndInvoiceId(
            UUID organizationId,
            UUID invoiceId
    );

    @Query("""
        SELECT COALESCE(SUM(p.amount), 0)
        FROM InvoicePayment p
        WHERE p.organization.id = :organizationId
          AND p.invoice.status = :invoiceStatus
          AND p.currencyCode = :currencyCode
        """)
    BigDecimal sumPaymentsForInvoiceStatusAndCurrency(
            @Param("organizationId") UUID organizationId,
            @Param("invoiceStatus") VendorInvoiceStatus invoiceStatus,
            @Param("currencyCode") String currencyCode
    );

    List<InvoicePayment> findAllByOrganizationIdAndCurrencyCodeAndPaymentDateBetween(
            UUID organizationId,
            String currencyCode,
            LocalDate startDate,
            LocalDate endDate
    );
}