package com.devsu.account.application.port.in;

import com.devsu.account.domain.model.Account;
import com.devsu.account.domain.model.Customer;
import com.devsu.account.domain.model.DateRange;
import com.devsu.account.domain.model.Movement;

import java.math.BigDecimal;
import java.util.List;

public record AccountStatement(Customer customer, DateRange range, List<AccountSummary> accounts) {
    public record AccountSummary(Account account, List<Movement> movements, BigDecimal totalCredits,
                                 BigDecimal totalDebits) {
    }
}
