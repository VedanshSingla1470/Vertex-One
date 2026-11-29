package com.vertexone.prod.finance.expense.repository;

import com.vertexone.prod.finance.expense.entity.Expense;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
}