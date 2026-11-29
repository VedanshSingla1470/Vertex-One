package com.vertexone.prod.finance.expense.service;

import com.vertexone.prod.finance.expense.dto.request.CreateExpenseRequest;
import com.vertexone.prod.finance.expense.dto.request.RejectExpenseRequest;
import com.vertexone.prod.finance.expense.dto.response.ExpenseResponse;
import com.vertexone.prod.finance.expense.entity.Expense;
import com.vertexone.prod.finance.expense.enums.ExpenseStatus;
import com.vertexone.prod.finance.expense.repository.ExpenseRepository;
import com.vertexone.prod.finance.service.FinanceAuthorizationService;
import com.vertexone.prod.identity.entity.User;
import com.vertexone.prod.identity.repository.UserRepository;
import com.vertexone.prod.membership.entity.Membership;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final FinanceAuthorizationService financeAuthorizationService;

    public ExpenseResponse createExpense(
            UUID organizationId,
            String actorEmail,
            CreateExpenseRequest request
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

        String expenseNumber = request.expenseNumber().trim();

        if (expenseRepository.existsByOrganizationIdAndExpenseNumber(
                organizationId,
                expenseNumber
        )) {
            throw new IllegalArgumentException(
                    "An expense with this expense number already exists"
            );
        }

        User actor = findUser(actorEmail);

        Expense expense = Expense.builder()
                .organization(membership.getOrganization())
                .expenseNumber(expenseNumber)
                .category(request.category().trim())
                .description(request.description().trim())
                .amount(request.amount())
                .currencyCode(request.currencyCode().toUpperCase())
                .expenseDate(request.expenseDate())
                .paymentMethod(normalize(request.paymentMethod()))
                .referenceNumber(normalize(request.referenceNumber()))
                .receiptUrl(normalize(request.receiptUrl()))
                .notes(normalize(request.notes()))
                .status(ExpenseStatus.DRAFT)
                .createdBy(actor)
                .build();

        return ExpenseResponse.from(expenseRepository.save(expense));
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> findExpenses(
            UUID organizationId,
            String actorEmail
    ) {
        financeAuthorizationService.requireActiveMembership(
                actorEmail,
                organizationId
        );

        return expenseRepository
                .findAllByOrganizationIdOrderByExpenseDateDescCreatedAtDesc(
                        organizationId
                )
                .stream()
                .map(ExpenseResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ExpenseResponse getExpense(
            UUID organizationId,
            UUID expenseId,
            String actorEmail
    ) {
        financeAuthorizationService.requireActiveMembership(
                actorEmail,
                organizationId
        );

        return ExpenseResponse.from(findExpense(organizationId, expenseId));
    }

    public ExpenseResponse submitExpense(
            UUID organizationId,
            UUID expenseId,
            String actorEmail
    ) {
        financeAuthorizationService.requireFinanceAccess(
                actorEmail,
                organizationId
        );

        Expense expense = findExpenseForUpdate(organizationId, expenseId);

        requireStatus(expense, ExpenseStatus.DRAFT);

        expense.setStatus(ExpenseStatus.SUBMITTED);

        return ExpenseResponse.from(expense);
    }

    public ExpenseResponse approveExpense(
            UUID organizationId,
            UUID expenseId,
            String actorEmail
    ) {
        financeAuthorizationService.requireFinanceAccess(
                actorEmail,
                organizationId
        );

        Expense expense = findExpenseForUpdate(organizationId, expenseId);

        requireStatus(expense, ExpenseStatus.SUBMITTED);

        User approver = findUser(actorEmail);

        if (expense.getCreatedBy().getId().equals(approver.getId())) {
            throw new IllegalStateException(
                    "Users cannot approve their own expenses"
            );
        }

        expense.setStatus(ExpenseStatus.APPROVED);
        expense.setApprovedBy(approver);
        expense.setApprovedAt(Instant.now());
        expense.setRejectionReason(null);

        return ExpenseResponse.from(expense);
    }

    public ExpenseResponse rejectExpense(
            UUID organizationId,
            UUID expenseId,
            String actorEmail,
            RejectExpenseRequest request
    ) {
        financeAuthorizationService.requireFinanceAccess(
                actorEmail,
                organizationId
        );

        Expense expense = findExpenseForUpdate(organizationId, expenseId);

        requireStatus(expense, ExpenseStatus.SUBMITTED);

        User reviewer = findUser(actorEmail);

        if (expense.getCreatedBy().getId().equals(reviewer.getId())) {
            throw new IllegalStateException(
                    "Users cannot reject their own expenses"
            );
        }

        expense.setStatus(ExpenseStatus.REJECTED);
        expense.setRejectionReason(request.reason().trim());

        return ExpenseResponse.from(expense);
    }

    public ExpenseResponse cancelExpense(
            UUID organizationId,
            UUID expenseId,
            String actorEmail
    ) {
        financeAuthorizationService.requireFinanceAccess(
                actorEmail,
                organizationId
        );

        Expense expense = findExpenseForUpdate(organizationId, expenseId);

        if (expense.getStatus() != ExpenseStatus.DRAFT
                && expense.getStatus() != ExpenseStatus.SUBMITTED) {
            throw new IllegalStateException(
                    "Only draft or submitted expenses can be cancelled"
            );
        }

        expense.setStatus(ExpenseStatus.CANCELLED);

        return ExpenseResponse.from(expense);
    }

    private Expense findExpense(
            UUID organizationId,
            UUID expenseId
    ) {
        return expenseRepository
                .findByIdAndOrganizationId(expenseId, organizationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Expense not found")
                );
    }

    private Expense findExpenseForUpdate(
            UUID organizationId,
            UUID expenseId
    ) {
        return expenseRepository
                .findByIdAndOrganizationIdForUpdate(expenseId, organizationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Expense not found")
                );
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );
    }

    private void requireStatus(
            Expense expense,
            ExpenseStatus expectedStatus
    ) {
        if (expense.getStatus() != expectedStatus) {
            throw new IllegalStateException(
                    "Expense must be in " + expectedStatus + " status"
            );
        }
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}