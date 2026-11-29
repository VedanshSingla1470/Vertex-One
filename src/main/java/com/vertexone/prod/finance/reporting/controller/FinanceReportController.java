package com.vertexone.prod.finance.reporting.controller;

import com.vertexone.prod.finance.reporting.dto.response.ExpenseCategoryReportResponse;
import com.vertexone.prod.finance.reporting.dto.response.FinanceDashboardResponse;
import com.vertexone.prod.finance.reporting.dto.response.MonthlyFinanceReportResponse;
import com.vertexone.prod.finance.reporting.service.FinanceReportService;

import lombok.RequiredArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/organizations/{organizationId}/finance/reports")
public class FinanceReportController {

    private final FinanceReportService financeReportService;

    @GetMapping("/dashboard")
    public FinanceDashboardResponse getDashboard(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "INR") String currencyCode,
            @AuthenticationPrincipal UserDetails principal
    ) {
        return financeReportService.getDashboard(
                organizationId,
                principal.getUsername(),
                currencyCode
        );
    }

    @GetMapping("/expenses/categories")
    public List<ExpenseCategoryReportResponse> getExpenseCategoryReport(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "INR") String currencyCode,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,
            @AuthenticationPrincipal UserDetails principal
    ) {
        return financeReportService.getExpenseCategoryReport(
                organizationId,
                principal.getUsername(),
                currencyCode,
                startDate,
                endDate
        );
    }

    @GetMapping("/monthly")
    public List<MonthlyFinanceReportResponse> getMonthlyReport(
            @PathVariable UUID organizationId,
            @RequestParam(defaultValue = "INR") String currencyCode,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,
            @AuthenticationPrincipal UserDetails principal
    ) {
        return financeReportService.getMonthlyReport(
                organizationId,
                principal.getUsername(),
                currencyCode,
                startDate,
                endDate
        );
    }
}