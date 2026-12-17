package com.devsu.account.application.port.in;

import com.devsu.account.domain.model.AccountType;

import java.math.BigDecimal;

public record OpenAccountCommand(String accountNumber, AccountType accountType, BigDecimal initialBalance,
                                 Boolean status, String customerId) {
}
