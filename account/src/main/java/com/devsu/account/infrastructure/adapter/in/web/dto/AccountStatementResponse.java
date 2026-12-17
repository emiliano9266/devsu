package com.devsu.account.infrastructure.adapter.in.web.dto;

import com.devsu.account.domain.model.AccountType;
import com.devsu.account.domain.model.MovementType;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record AccountStatementResponse(
        CustomerInfo customer,
        LocalDate startDate,
        LocalDate endDate,
        List<AccountDetail> accounts,
        List<MovementLine> details) {
    public record CustomerInfo(String customerId, String name) {
    }

    public record AccountDetail(
            String accountNumber,
            AccountType accountType,
            BigDecimal initialBalance,
            BigDecimal availableBalance,
            Boolean status,
            BigDecimal totalCredits,
            BigDecimal totalDebits,
            List<MovementDetail> movements) {
    }

    public record MovementDetail(
            Long id,
            LocalDateTime date,
            MovementType movementType,
            BigDecimal amount,
            BigDecimal previousBalance,
            BigDecimal balance) {
    }

    public record MovementLine(
            @JsonFormat(pattern = "d/M/yyyy") LocalDate date,
            String customer,
            String accountNumber,
            AccountType accountType,
            BigDecimal initialBalance,
            Boolean status,
            BigDecimal movement,
            BigDecimal availableBalance) {
    }
}
