package com.vertexone.prod.finance.invoice.service;

import com.vertexone.prod.finance.invoice.dto.request.CreateVendorInvoiceRequest;
import com.vertexone.prod.finance.invoice.dto.request.RejectVendorInvoiceRequest;
import com.vertexone.prod.finance.invoice.dto.request.VendorInvoiceItemRequest;

import com.vertexone.prod.finance.invoice.dto.response.VendorInvoiceResponse;

import com.vertexone.prod.finance.invoice.entity.VendorInvoice;
import com.vertexone.prod.finance.invoice.entity.VendorInvoiceItem;

import com.vertexone.prod.finance.invoice.enums.VendorInvoiceStatus;

import com.vertexone.prod.finance.invoice.repository.VendorInvoiceItemRepository;
import com.vertexone.prod.finance.invoice.repository.VendorInvoiceRepository;

import com.vertexone.prod.finance.service.FinanceAuthorizationService;

import com.vertexone.prod.identity.entity.User;
import com.vertexone.prod.identity.repository.UserRepository;

import com.vertexone.prod.membership.entity.Membership;

import com.vertexone.prod.procurement.purchaseorder.entity.PurchaseOrder;
import com.vertexone.prod.procurement.purchaseorder.entity.PurchaseOrderItem;
import com.vertexone.prod.procurement.purchaseorder.enums.PurchaseOrderStatus;
import com.vertexone.prod.procurement.purchaseorder.repository.PurchaseOrderRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;

@Service
public class VendorInvoiceService {

    private static final List<VendorInvoiceStatus> COMMITTED_STATUSES =
            List.of(
                    VendorInvoiceStatus.SUBMITTED,
                    VendorInvoiceStatus.APPROVED
            );

    private final VendorInvoiceRepository invoiceRepository;

    private final VendorInvoiceItemRepository invoiceItemRepository;

    private final PurchaseOrderRepository purchaseOrderRepository;

    private final UserRepository userRepository;

    private final FinanceAuthorizationService authorizationService;

    public VendorInvoiceService(
            VendorInvoiceRepository invoiceRepository,
            VendorInvoiceItemRepository invoiceItemRepository,
            PurchaseOrderRepository purchaseOrderRepository,
            UserRepository userRepository,
            FinanceAuthorizationService authorizationService) {

        this.invoiceRepository = invoiceRepository;
        this.invoiceItemRepository = invoiceItemRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.userRepository = userRepository;
        this.authorizationService = authorizationService;
    }

    // ----------------------------------------------------
    // CREATE INVOICE
    // ----------------------------------------------------

    @Transactional
    public VendorInvoiceResponse create(
            UUID organizationId,
            String actorEmail,
            CreateVendorInvoiceRequest request) {

        Membership membership = authorizationService.requireFinanceAccess(
                actorEmail,
                organizationId
        );

        PurchaseOrder purchaseOrder = purchaseOrderRepository
                .findByIdAndOrganizationIdForUpdate(
                        request.purchaseOrderId(),
                        organizationId
                )
                .orElseThrow(() ->
                        new IllegalArgumentException("Purchase order not found.")
                );

        validatePurchaseOrderOrganization(
                purchaseOrder,
                organizationId
        );

        if (purchaseOrder.getStatus() == PurchaseOrderStatus.DRAFT
                || purchaseOrder.getStatus() == PurchaseOrderStatus.PENDING_APPROVAL
                || purchaseOrder.getStatus() == PurchaseOrderStatus.CANCELLED) {

            throw new IllegalStateException(
                    "Cannot create an invoice for a purchase order in its current status."
            );
        }

        if (request.dueDate() != null
                && request.dueDate().isBefore(request.invoiceDate())) {

            throw new IllegalArgumentException(
                    "Invoice due date cannot be earlier than invoice date."
            );
        }

        String invoiceNumber = request.invoiceNumber().trim();

        UUID vendorId = purchaseOrder.getVendor().getId();

        if (invoiceRepository.existsByOrganizationIdAndVendorIdAndInvoiceNumber(
                organizationId,
                vendorId,
                invoiceNumber)) {

            throw new IllegalArgumentException(
                    "An invoice with this number already exists for this vendor."
            );
        }

        User creator = findUser(actorEmail);

        VendorInvoice invoice = VendorInvoice.builder()
                .organization(membership.getOrganization())
                .vendor(purchaseOrder.getVendor())
                .purchaseOrder(purchaseOrder)
                .invoiceNumber(invoiceNumber)
                .invoiceDate(request.invoiceDate())
                .dueDate(request.dueDate())
                .currencyCode(
                        request.currencyCode() == null
                                ? "INR"
                                : request.currencyCode()
                )
                .subtotal(BigDecimal.ZERO)
                .taxTotal(BigDecimal.ZERO)
                .grandTotal(BigDecimal.ZERO)
                .status(VendorInvoiceStatus.DRAFT)
                .notes(request.notes())
                .createdBy(creator)
                .build();

        Map<UUID, PurchaseOrderItem> purchaseOrderItems = new HashMap<>();

        for (PurchaseOrderItem item : purchaseOrder.getItems()) {
            purchaseOrderItems.put(item.getId(), item);
        }

        Set<UUID> processedItems = new HashSet<>();

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal taxTotal = BigDecimal.ZERO;

        for (VendorInvoiceItemRequest itemRequest : request.items()) {

            if (!processedItems.add(itemRequest.purchaseOrderItemId())) {

                throw new IllegalArgumentException(
                        "Duplicate purchase order item in invoice."
                );
            }

            PurchaseOrderItem purchaseOrderItem =
                    purchaseOrderItems.get(itemRequest.purchaseOrderItemId());

            if (purchaseOrderItem == null) {

                throw new IllegalArgumentException(
                        "Invoice item does not belong to the selected purchase order."
                );
            }

            BigDecimal receivedQuantity =
                    zeroIfNull(purchaseOrderItem.getReceivedQuantity());

            if (itemRequest.invoicedQuantity().compareTo(receivedQuantity) > 0) {

                throw new IllegalArgumentException(
                        "Invoiced quantity cannot exceed received quantity."
                );
            }

            if (itemRequest.unitPrice().compareTo(
                    purchaseOrderItem.getUnitPrice()) != 0) {

                throw new IllegalArgumentException(
                        "Invoice unit price must match the purchase order unit price."
                );
            }

            BigDecimal lineSubtotal = itemRequest.invoicedQuantity()
                    .multiply(itemRequest.unitPrice())
                    .setScale(4, RoundingMode.HALF_UP);

            BigDecimal lineTax = lineSubtotal
                    .multiply(itemRequest.taxRate())
                    .divide(
                            new BigDecimal("100"),
                            4,
                            RoundingMode.HALF_UP
                    );

            BigDecimal lineTotal = lineSubtotal.add(lineTax);

            VendorInvoiceItem invoiceItem = VendorInvoiceItem.builder()
                    .purchaseOrderItem(purchaseOrderItem)
                    .product(purchaseOrderItem.getProduct())
                    .invoicedQuantity(itemRequest.invoicedQuantity())
                    .unitPrice(itemRequest.unitPrice())
                    .taxRate(itemRequest.taxRate())
                    .lineSubtotal(lineSubtotal)
                    .taxAmount(lineTax)
                    .lineTotal(lineTotal)
                    .notes(itemRequest.notes())
                    .build();

            invoice.addItem(invoiceItem);

            subtotal = subtotal.add(lineSubtotal);
            taxTotal = taxTotal.add(lineTax);
        }

        invoice.setSubtotal(subtotal);
        invoice.setTaxTotal(taxTotal);
        invoice.setGrandTotal(subtotal.add(taxTotal));

        VendorInvoice savedInvoice = invoiceRepository.save(invoice);

        return VendorInvoiceResponse.from(savedInvoice);
    }

    // ----------------------------------------------------
    // LIST INVOICES
    // ----------------------------------------------------

    @Transactional(readOnly = true)
    public List<VendorInvoiceResponse> findAll(
            UUID organizationId,
            String actorEmail,
            VendorInvoiceStatus status) {

        authorizationService.requireActiveMembership(
                actorEmail,
                organizationId
        );

        List<VendorInvoice> invoices;

        if (status == null) {

            invoices = invoiceRepository
                    .findByOrganizationIdOrderByCreatedAtDesc(organizationId);

        } else {

            invoices = invoiceRepository
                    .findByOrganizationIdAndStatusOrderByCreatedAtDesc(
                            organizationId,
                            status
                    );
        }

        return invoices.stream()
                .map(VendorInvoiceResponse::from)
                .toList();
    }

    // ----------------------------------------------------
    // GET SINGLE INVOICE
    // ----------------------------------------------------

    @Transactional(readOnly = true)
    public VendorInvoiceResponse findById(
            UUID organizationId,
            UUID invoiceId,
            String actorEmail) {

        authorizationService.requireActiveMembership(
                actorEmail,
                organizationId
        );

        VendorInvoice invoice = getInvoice(
                invoiceId,
                organizationId
        );

        return VendorInvoiceResponse.from(invoice);
    }

    // ----------------------------------------------------
    // SUBMIT INVOICE
    // ----------------------------------------------------

    @Transactional
    public VendorInvoiceResponse submit(
            UUID organizationId,
            UUID invoiceId,
            String actorEmail) {

        authorizationService.requireFinanceAccess(
                actorEmail,
                organizationId
        );

        VendorInvoice invoice = getInvoiceForUpdate(
                invoiceId,
                organizationId
        );

        requireStatus(invoice, VendorInvoiceStatus.DRAFT);

        PurchaseOrder purchaseOrder = lockPurchaseOrder(
                invoice,
                organizationId
        );

        validateInvoiceMatching(
                invoice,
                purchaseOrder,
                organizationId
        );

        invoice.setStatus(VendorInvoiceStatus.SUBMITTED);
        invoice.setSubmittedAt(Instant.now());

        return VendorInvoiceResponse.from(
                invoiceRepository.save(invoice)
        );
    }

    // ----------------------------------------------------
    // APPROVE INVOICE
    // ----------------------------------------------------

    @Transactional
    public VendorInvoiceResponse approve(
            UUID organizationId,
            UUID invoiceId,
            String actorEmail) {

        authorizationService.requireFinanceAccess(
                actorEmail,
                organizationId
        );

        VendorInvoice invoice = getInvoiceForUpdate(
                invoiceId,
                organizationId
        );

        requireStatus(invoice, VendorInvoiceStatus.SUBMITTED);

        PurchaseOrder purchaseOrder = lockPurchaseOrder(
                invoice,
                organizationId
        );

        validateInvoiceMatching(
                invoice,
                purchaseOrder,
                organizationId
        );

        invoice.setStatus(VendorInvoiceStatus.APPROVED);
        invoice.setApprovedAt(Instant.now());
        invoice.setApprovedBy(findUser(actorEmail));
        invoice.setRejectionReason(null);

        return VendorInvoiceResponse.from(
                invoiceRepository.save(invoice)
        );
    }

    // ----------------------------------------------------
    // REJECT INVOICE
    // ----------------------------------------------------

    @Transactional
    public VendorInvoiceResponse reject(
            UUID organizationId,
            UUID invoiceId,
            String actorEmail,
            RejectVendorInvoiceRequest request) {

        authorizationService.requireFinanceAccess(
                actorEmail,
                organizationId
        );

        VendorInvoice invoice = getInvoiceForUpdate(
                invoiceId,
                organizationId
        );

        requireStatus(invoice, VendorInvoiceStatus.SUBMITTED);

        invoice.setStatus(VendorInvoiceStatus.REJECTED);
        invoice.setRejectionReason(request.reason().trim());

        return VendorInvoiceResponse.from(
                invoiceRepository.save(invoice)
        );
    }

    // ----------------------------------------------------
    // CANCEL INVOICE
    // ----------------------------------------------------

    @Transactional
    public VendorInvoiceResponse cancel(
            UUID organizationId,
            UUID invoiceId,
            String actorEmail) {

        authorizationService.requireFinanceAccess(
                actorEmail,
                organizationId
        );

        VendorInvoice invoice = getInvoiceForUpdate(
                invoiceId,
                organizationId
        );

        if (invoice.getStatus() != VendorInvoiceStatus.DRAFT
                && invoice.getStatus() != VendorInvoiceStatus.SUBMITTED) {

            throw new IllegalStateException(
                    "Only draft or submitted invoices can be cancelled."
            );
        }

        invoice.setStatus(VendorInvoiceStatus.CANCELLED);

        return VendorInvoiceResponse.from(
                invoiceRepository.save(invoice)
        );
    }

    // ----------------------------------------------------
    // INVOICE MATCHING
    // ----------------------------------------------------

    private void validateInvoiceMatching(
            VendorInvoice invoice,
            PurchaseOrder purchaseOrder,
            UUID organizationId) {

        validatePurchaseOrderOrganization(
                purchaseOrder,
                organizationId
        );

        if (!purchaseOrder.getVendor().getId()
                .equals(invoice.getVendor().getId())) {

            throw new IllegalStateException(
                    "Invoice vendor does not match purchase order vendor."
            );
        }

        Map<UUID, PurchaseOrderItem> purchaseOrderItems = new HashMap<>();

        for (PurchaseOrderItem item : purchaseOrder.getItems()) {
            purchaseOrderItems.put(item.getId(), item);
        }

        for (VendorInvoiceItem invoiceItem : invoice.getItems()) {

            PurchaseOrderItem purchaseOrderItem =
                    purchaseOrderItems.get(
                            invoiceItem.getPurchaseOrderItem().getId()
                    );

            if (purchaseOrderItem == null) {

                throw new IllegalStateException(
                        "Invoice contains an item outside its purchase order."
                );
            }

            BigDecimal alreadyCommitted =
                    invoiceItemRepository.sumCommittedQuantity(
                            organizationId,
                            purchaseOrderItem.getId(),
                            COMMITTED_STATUSES,
                            invoice.getId()
                    );

            BigDecimal totalInvoiced = alreadyCommitted.add(
                    invoiceItem.getInvoicedQuantity()
            );

            BigDecimal receivedQuantity =
                    zeroIfNull(purchaseOrderItem.getReceivedQuantity());

            if (totalInvoiced.compareTo(receivedQuantity) > 0) {

                throw new IllegalStateException(
                        "Invoice quantity exceeds the remaining received quantity."
                );
            }

            if (invoiceItem.getUnitPrice().compareTo(
                    purchaseOrderItem.getUnitPrice()) != 0) {

                throw new IllegalStateException(
                        "Invoice price does not match purchase order price."
                );
            }
        }
    }

    // ----------------------------------------------------
    // HELPERS
    // ----------------------------------------------------

    private PurchaseOrder lockPurchaseOrder(
            VendorInvoice invoice,
            UUID organizationId) {

        return purchaseOrderRepository
                .findByIdAndOrganizationIdForUpdate(
                        invoice.getPurchaseOrder().getId(),
                        organizationId
                )
                .orElseThrow(() ->
                        new IllegalArgumentException("Purchase order not found.")
                );
    }

    private void validatePurchaseOrderOrganization(
            PurchaseOrder purchaseOrder,
            UUID organizationId) {

        if (purchaseOrder.getOrganization() == null
                || !organizationId.equals(
                purchaseOrder.getOrganization().getId())) {

            throw new AccessDeniedException(
                    "Purchase order does not belong to this organization."
            );
        }
    }

    private VendorInvoice getInvoice(
            UUID invoiceId,
            UUID organizationId) {

        return invoiceRepository
                .findByIdAndOrganizationId(invoiceId, organizationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Vendor invoice not found.")
                );
    }

    private VendorInvoice getInvoiceForUpdate(
            UUID invoiceId,
            UUID organizationId) {

        return invoiceRepository
                .findByIdAndOrganizationIdForUpdate(
                        invoiceId,
                        organizationId
                )
                .orElseThrow(() ->
                        new IllegalArgumentException("Vendor invoice not found.")
                );
    }

    private User findUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Authenticated user not found.")
                );
    }

    private void requireStatus(
            VendorInvoice invoice,
            VendorInvoiceStatus expectedStatus) {

        if (invoice.getStatus() != expectedStatus) {

            throw new IllegalStateException(
                    "Invoice must be in " + expectedStatus + " status."
            );
        }
    }

    private BigDecimal zeroIfNull(BigDecimal value) {

        return value == null ? BigDecimal.ZERO : value;
    }
}