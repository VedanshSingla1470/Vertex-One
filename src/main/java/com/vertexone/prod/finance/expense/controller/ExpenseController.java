package com.vertexone.prod.finance.expense.controller;

import com.vertexone.prod.finance.expense.dto.request.CreateExpenseRequest;
import com.vertexone.prod.finance.expense.dto.request.RejectExpenseRequest;
import com.vertexone.prod.finance.expense.dto.response.ExpenseResponse;
import com.vertexone.prod.finance.expense.service.ExpenseService;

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
@RequestMapping("/api/v1/organizations/{organizationId}/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponse createExpense(
            @PathVariable UUID organizationId,
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody CreateExpenseRequest request
    ) {
        return expenseService.createExpense(
                organizationId,
                principal.getUsername(),
                request
        );
    }

    @GetMapping
    public List<ExpenseResponse> findExpenses(
            @PathVariable UUID organizationId,
            @AuthenticationPrincipal UserDetails principal
    ) {
        return expenseService.findExpenses(
                organizationId,
                principal.getUsername()
        );
    }

    @GetMapping("/{expenseId}")
    public ExpenseResponse getExpense(
            @PathVariable UUID organizationId,
            @PathVariable UUID expenseId,
            @AuthenticationPrincipal UserDetails principal
    ) {
        return expenseService.getExpense(
                organizationId,
                expenseId,
                principal.getUsername()
        );
    }

    @PatchMapping("/{expenseId}/submit")
    public ExpenseResponse submitExpense(
            @PathVariable UUID organizationId,
            @PathVariable UUID expenseId,
            @AuthenticationPrincipal UserDetails principal
    ) {
        return expenseService.submitExpense(
                organizationId,
                expenseId,
                principal.getUsername()
        );
    }

    @PatchMapping("/{expenseId}/approve")
    public ExpenseResponse approveExpense(
            @PathVariable UUID organizationId,
            @PathVariable UUID expenseId,
            @AuthenticationPrincipal UserDetails principal
    ) {
        return expenseService.approveExpense(
                organizationId,
                expenseId,
                principal.getUsername()
        );
    }

    @PatchMapping("/{expenseId}/reject")
    public ExpenseResponse rejectExpense(
            @PathVariable UUID organizationId,
            @PathVariable UUID expenseId,
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody RejectExpenseRequest request
    ) {
        return expenseService.rejectExpense(
                organizationId,
                expenseId,
                principal.getUsername(),
                request
        );
    }

    @PatchMapping("/{expenseId}/cancel")
    public ExpenseResponse cancelExpense(
            @PathVariable UUID organizationId,
            @PathVariable UUID expenseId,
            @AuthenticationPrincipal UserDetails principal
    ) {
        return expenseService.cancelExpense(
                organizationId,
                expenseId,
                principal.getUsername()
        );
    }
}