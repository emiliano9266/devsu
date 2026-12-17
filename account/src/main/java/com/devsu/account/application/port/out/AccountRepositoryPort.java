package com.devsu.account.application.port.out;

import com.devsu.account.domain.model.Account;
import com.devsu.account.domain.model.PageResult;

import java.util.List;
import java.util.Optional;

public interface AccountRepositoryPort {
    Account save(Account account);

    Optional<Account> findByAccountNumber(String accountNumber);

    Optional<Account> findByAccountNumberForUpdate(String accountNumber);

    PageResult<Account> findAll(String customerId, int page, int size);

    List<Account> findByCustomerId(String customerId);

    boolean existsByAccountNumber(String accountNumber);
}
