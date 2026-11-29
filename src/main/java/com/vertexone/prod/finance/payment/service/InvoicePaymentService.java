package com.vertexone.prod.finance.payment.service;

import com.vertexone.prod.finance.invoice.entity.VendorInvoice;
import com.vertexone.prod.finance.invoice.enums.VendorInvoiceStatus;
import com.vertexone.prod.finance.invoice.repository.VendorInvoiceRepository;
import com.vertexone.prod.finance.payment.dto.request.RecordInvoicePaymentRequest;
import com.vertexone.prod.finance.payment.dto.response.InvoicePaymentResponse;
import com.vertexone.prod.finance.payment.dto.response.InvoicePaymentSummaryResponse;
import com.vertexone.prod.finance.payment.entity.InvoicePayment;
import com.vertexone.prod.finance.payment.repository.InvoicePaymentRepository;
import com.vertexone.prod.identity.entity.User;
import com.vertexone.prod.identity.repository.UserRepository;
import com.vertexone.prod.membership.entity.Membership;
import com.vertexone.prod.finance.service.FinanceAuthorizationService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class InvoicePaymentService {

    private final InvoicePaymentRepository paymentRepository;
    private final VendorInvoiceRepository invoiceRepository;
    private final UserRepository userRepository;
    private final FinanceAuthorizationService financeAuthorizationService;

    public InvoicePaymentResponse recordPayment(
            UUID organizationId,
            UUID invoiceId,
            String actorEmail,
            RecordInvoicePaymentRequest request
    ) {
        financeAuthorizationService.requireFinanceAccess(
                actorEmail,
                organizationId
        );

        Membership membership =
                financeAuthorizationService.requireActiveMembership(
                        actorEmail,
                        organizationId
                );

        VendorInvoice invoice = invoiceRepository
                .findByIdAndOrganizationIdForUpdate(invoiceId, organizationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invoice not found")
                );

        if (invoice.getStatus() != VendorInvoiceStatus.APPROVED) {
            throw new IllegalStateException(
                    "Payments can only be recorded against approved invoices"
            );
        }

        BigDecimal invoiceTotal = invoice.getGrandTotal();

        if (invoiceTotal == null || invoiceTotal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException(
                    "Invoice total must be greater than zero"
            );
        }

        BigDecimal totalPaid = paymentRepository.calculateTotalPaid(
                organizationId,
                invoiceId
        );

        if (totalPaid == null) {
            totalPaid = BigDecimal.ZERO;
        }

        BigDecimal outstanding = invoiceTotal.subtract(totalPaid);

        if (request.amount().compareTo(outstanding) > 0) {
            throw new IllegalArgumentException(
                    "Payment exceeds the outstanding invoice balance. "
                            + "Outstanding amount: " + outstanding
            );
        }

        User recordedBy = userRepository
                .findByEmail(actorEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        InvoicePayment payment = InvoicePayment.builder()
                .organization(membership.getOrganization())
                .invoice(invoice)
                .paymentReference(request.paymentReference())
                .paymentDate(request.paymentDate())
                .amount(request.amount())
                .currencyCode(invoice.getCurrencyCode())
                .paymentMethod(request.paymentMethod().trim())
                .notes(request.notes())
                .recordedBy(recordedBy)
                .build();

        InvoicePayment savedPayment = paymentRepository.saveAndFlush(payment);

        return InvoicePaymentResponse.from(savedPayment);
    }

    @Transactional(readOnly = true)
    public List<InvoicePaymentResponse> findPayments(
            UUID organizationId,
            UUID invoiceId,
            String actorEmail
    ) {
        financeAuthorizationService.requireActiveMembership(
                actorEmail,
                organizationId
        );

        ensureInvoiceExists(organizationId, invoiceId);

        return paymentRepository
                .findAllByOrganizationIdAndInvoiceIdOrderByPaymentDateDescCreatedAtDesc(
                        organizationId,
                        invoiceId
                )
                .stream()
                .map(InvoicePaymentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public InvoicePaymentSummaryResponse getPaymentSummary(
            UUID organizationId,
            UUID invoiceId,
            String actorEmail
    ) {
        financeAuthorizationService.requireActiveMembership(
                actorEmail,
                organizationId
        );

        VendorInvoice invoice = ensureInvoiceExists(
                organizationId,
                invoiceId
        );

        BigDecimal totalPaid = paymentRepository.calculateTotalPaid(
                organizationId,
                invoiceId
        );

        if (totalPaid == null) {
            totalPaid = BigDecimal.ZERO;
        }

        long paymentCount = paymentRepository.countByOrganizationIdAndInvoiceId(
                organizationId,
                invoiceId
        );

        return InvoicePaymentSummaryResponse.from(
                invoice,
                totalPaid,
                paymentCount
        );
    }

    private VendorInvoice ensureInvoiceExists(
            UUID organizationId,
            UUID invoiceId
    ) {
        return invoiceRepository
                .findByIdAndOrganizationId(invoiceId, organizationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invoice not found")
                );
    }
}