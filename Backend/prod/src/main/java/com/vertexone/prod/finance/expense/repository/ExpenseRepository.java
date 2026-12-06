package com.vertexone.prod.finance.expense.repository;

import com.vertexone.prod.finance.expense.entity.Expense;

import com.vertexone.prod.finance.expense.enums.ExpenseStatus;
import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExpenseRepository extends JpaRepository<Expense, UUID> {

    List<Expense> findAllByOrganizationIdOrderByExpenseDateDescCreatedAtDesc(
            UUID organizationId
    );

    Optional<Expense> findByIdAndOrganizationId(
            UUID expenseId,
            UUID organizationId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT e
            FROM Expense e
            WHERE e.id = :expenseId
              AND e.organization.id = :organizationId
            """)
    Optional<Expense> findByIdAndOrganizationIdForUpdate(
            @Param("expenseId") UUID expenseId,
            @Param("organizationId") UUID organizationId
    );

    boolean existsByOrganizationIdAndExpenseNumber(
            UUID organizationId,
            String expenseNumber
    );

    @Query("""
        SELECT COALESCE(SUM(e.amount), 0)
        FROM Expense e
        WHERE e.organization.id = :organizationId
          AND e.status = :status
          AND e.currencyCode = :currencyCode
        """)
    BigDecimal sumByOrganizationAndStatusAndCurrency(
            @Param("organizationId") UUID organizationId,
            @Param("status") ExpenseStatus status,
            @Param("currencyCode") String currencyCode
    );

    long countByOrganizationIdAndStatusAndCurrencyCode(
            UUID organizationId,
            ExpenseStatus status,
            String currencyCode
    );

    List<Expense> findAllByOrganizationIdAndCurrencyCodeAndExpenseDateBetween(
            UUID organizationId,
            String currencyCode,
            LocalDate startDate,
            LocalDate endDate
    );

    List<Expense> findAllByOrganizationIdAndCurrencyCodeAndStatusAndExpenseDateBetween(
            UUID organizationId,
            String currencyCode,
            ExpenseStatus status,
            LocalDate startDate,
            LocalDate endDate
    );
}