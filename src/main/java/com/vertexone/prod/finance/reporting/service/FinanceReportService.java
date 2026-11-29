package com.vertexone.prod.finance.reporting.service;

import com.vertexone.prod.finance.expense.entity.Expense;
import com.vertexone.prod.finance.expense.enums.ExpenseStatus;
import com.vertexone.prod.finance.expense.repository.ExpenseRepository;
import com.vertexone.prod.finance.invoice.enums.VendorInvoiceStatus;
import com.vertexone.prod.finance.invoice.repository.VendorInvoiceRepository;
import com.vertexone.prod.finance.payment.entity.InvoicePayment;
import com.vertexone.prod.finance.payment.repository.InvoicePaymentRepository;
import com.vertexone.prod.finance.reporting.dto.response.ExpenseCategoryReportResponse;
import com.vertexone.prod.finance.reporting.dto.response.FinanceDashboardResponse;
import com.vertexone.prod.finance.reporting.dto.response.MonthlyFinanceReportResponse;
import com.vertexone.prod.finance.service.FinanceAuthorizationService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FinanceReportService {

    private final VendorInvoiceRepository invoiceRepository;
    private final InvoicePaymentRepository paymentRepository;
    private final ExpenseRepository expenseRepository;
    private final FinanceAuthorizationService financeAuthorizationService;

    public FinanceDashboardResponse getDashboard(
            UUID organizationId,
            String actorEmail,
            String currencyCode
    ) {
        authorize(actorEmail, organizationId);
        String currency = normalizeCurrency(currencyCode);

        BigDecimal approvedInvoices =
                invoiceRepository.sumByOrganizationAndStatusAndCurrency(
                        organizationId,
                        VendorInvoiceStatus.APPROVED,
                        currency
                );

        BigDecimal paymentsMade =
                paymentRepository.sumPaymentsForInvoiceStatusAndCurrency(
                        organizationId,
                        VendorInvoiceStatus.APPROVED,
                        currency
                );

        BigDecimal approvedExpenses =
                expenseRepository.sumByOrganizationAndStatusAndCurrency(
                        organizationId,
                        ExpenseStatus.APPROVED,
                        currency
                );

        long invoiceCount =
                invoiceRepository.countByOrganizationIdAndStatusAndCurrencyCode(
                        organizationId,
                        VendorInvoiceStatus.APPROVED,
                        currency
                );

        long expenseCount =
                expenseRepository.countByOrganizationIdAndStatusAndCurrencyCode(
                        organizationId,
                        ExpenseStatus.APPROVED,
                        currency
                );

        BigDecimal outstanding = approvedInvoices
                .subtract(paymentsMade)
                .max(BigDecimal.ZERO);

        return new FinanceDashboardResponse(
                organizationId,
                currency,
                approvedInvoices,
                paymentsMade,
                outstanding,
                approvedExpenses,
                invoiceCount,
                expenseCount
        );
    }

    public List<ExpenseCategoryReportResponse> getExpenseCategoryReport(
            UUID organizationId,
            String actorEmail,
            String currencyCode,
            LocalDate startDate,
            LocalDate endDate
    ) {
        authorize(actorEmail, organizationId);
        validateDateRange(startDate, endDate);

        String currency = normalizeCurrency(currencyCode);

        List<Expense> expenses =
                expenseRepository
                        .findAllByOrganizationIdAndCurrencyCodeAndStatusAndExpenseDateBetween(
                                organizationId,
                                currency,
                                ExpenseStatus.APPROVED,
                                startDate,
                                endDate
                        );

        return expenses.stream()
                .collect(Collectors.groupingBy(
                        expense -> expense.getCategory().trim(),
                        TreeMap::new,
                        Collectors.toList()
                ))
                .entrySet()
                .stream()
                .map(entry -> {
                    BigDecimal total = entry.getValue()
                            .stream()
                            .map(Expense::getAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    return new ExpenseCategoryReportResponse(
                            entry.getKey(),
                            total,
                            entry.getValue().size()
                    );
                })
                .toList();
    }

    public List<MonthlyFinanceReportResponse> getMonthlyReport(
            UUID organizationId,
            String actorEmail,
            String currencyCode,
            LocalDate startDate,
            LocalDate endDate
    ) {
        authorize(actorEmail, organizationId);
        validateDateRange(startDate, endDate);

        String currency = normalizeCurrency(currencyCode);

        List<InvoicePayment> payments =
                paymentRepository
                        .findAllByOrganizationIdAndCurrencyCodeAndPaymentDateBetween(
                                organizationId,
                                currency,
                                startDate,
                                endDate
                        );

        List<Expense> expenses =
                expenseRepository
                        .findAllByOrganizationIdAndCurrencyCodeAndStatusAndExpenseDateBetween(
                                organizationId,
                                currency,
                                ExpenseStatus.APPROVED,
                                startDate,
                                endDate
                        );

        Map<YearMonth, BigDecimal> monthlyPayments = new TreeMap<>();
        Map<YearMonth, BigDecimal> monthlyExpenses = new TreeMap<>();

        payments.forEach(payment -> {
            YearMonth month = YearMonth.from(payment.getPaymentDate());

            monthlyPayments.merge(
                    month,
                    payment.getAmount(),
                    BigDecimal::add
            );
        });

        expenses.forEach(expense -> {
            YearMonth month = YearMonth.from(expense.getExpenseDate());

            monthlyExpenses.merge(
                    month,
                    expense.getAmount(),
                    BigDecimal::add
            );
        });

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM");

        YearMonth firstMonth = YearMonth.from(startDate);
        YearMonth lastMonth = YearMonth.from(endDate);

        List<MonthlyFinanceReportResponse> result = new ArrayList<>();

        for (YearMonth month = firstMonth;
             !month.isAfter(lastMonth);
             month = month.plusMonths(1)) {

            result.add(new MonthlyFinanceReportResponse(
                    month.format(formatter),
                    monthlyPayments.getOrDefault(month, BigDecimal.ZERO),
                    monthlyExpenses.getOrDefault(month, BigDecimal.ZERO)
            ));
        }

        return result;
    }

    private void authorize(String actorEmail, UUID organizationId) {
        financeAuthorizationService.requireActiveMembership(
                actorEmail,
                organizationId
        );
    }

    private String normalizeCurrency(String currencyCode) {
        if (currencyCode == null
                || !currencyCode.matches("(?i)^[a-z]{3}$")) {
            throw new IllegalArgumentException(
                    "A valid three-letter currency code is required"
            );
        }

        return currencyCode.toUpperCase(Locale.ROOT);
    }

    private void validateDateRange(
            LocalDate startDate,
            LocalDate endDate
    ) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Start date and end date are required"
            );
        }

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date"
            );
        }

        if (startDate.plusYears(5).isBefore(endDate)) {
            throw new IllegalArgumentException(
                    "Report date range cannot exceed five years"
            );
        }
    }
}