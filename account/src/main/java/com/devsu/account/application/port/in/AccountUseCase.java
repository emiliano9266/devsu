package com.devsu.account.application.port.in;

import com.devsu.account.domain.model.Account;
import com.devsu.account.domain.model.PageResult;

public interface AccountUseCase {
    Account open(OpenAccountCommand command);

    Account getByAccountNumber(String accountNumber);

    PageResult<Account> list(String customerId, int page, int size);

    Account update(String accountNumber, UpdateAccountCommand command);
}
