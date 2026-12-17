package com.devsu.account.application.port.in;

import com.devsu.account.domain.model.DateRange;

public interface AccountStatementUseCase {
    AccountStatement generate(String customerId, DateRange range);
}
