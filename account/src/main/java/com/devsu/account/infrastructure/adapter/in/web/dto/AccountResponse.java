package com.devsu.account.infrastructure.adapter.in.web.dto;

import com.devsu.account.domain.model.AccountType;

import java.math.BigDecimal;

public record AccountResponse(
        Long id,
        String accountNumber,
        AccountType accountType,
        BigDecimal initialBalance,
        BigDecimal availableBalance,
        Boolean status,
        String customerId) {
}
