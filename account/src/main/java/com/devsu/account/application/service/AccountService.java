package com.devsu.account.application.service;

import com.devsu.account.application.port.in.AccountUseCase;
import com.devsu.account.application.port.in.OpenAccountCommand;
import com.devsu.account.application.port.in.UpdateAccountCommand;
import com.devsu.account.application.port.out.AccountRepositoryPort;
import com.devsu.account.application.port.out.CustomerRepositoryPort;
import com.devsu.account.domain.exception.BusinessRuleException;
import com.devsu.account.domain.exception.DuplicateResourceException;
import com.devsu.account.domain.exception.ResourceNotFoundException;
import com.devsu.account.domain.model.Account;
import com.devsu.account.domain.model.Customer;
import com.devsu.account.domain.model.PageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
public class AccountService implements AccountUseCase {
    private final AccountRepositoryPort accountRepository;
    private final CustomerRepositoryPort customerRepository;

    @Override
    @Transactional
    public Account open(OpenAccountCommand command) {
        Customer customer = customerRepository.findById(command.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", command.customerId()));

        throwExceptionIfUserIsInactive(command, customer);

        throwExceptionIfAccountAlreadyExist(command);

        Account account = Account.open(command.accountNumber(), command.accountType(), command.initialBalance(),
                command.status(), customer.getCustomerId());

        Account saved = accountRepository.save(account);

        log.info("Account {} opened for customer {}", saved.getAccountNumber(), saved.getCustomerId());

        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Account getByAccountNumber(String accountNumber) {
        return find(accountNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<Account> list(String customerId, int page, int size) {
        return accountRepository.findAll(customerId, page, size);
    }

    @Override
    @Transactional
    public Account update(String accountNumber, UpdateAccountCommand command) {
        Account account = find(accountNumber);
        account.update(command.accountType(), command.status());
        return accountRepository.save(account);
    }

    private Account find(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta", accountNumber));
    }

    private void throwExceptionIfAccountAlreadyExist(OpenAccountCommand command) throws DuplicateResourceException {
        if (accountRepository.existsByAccountNumber(command.accountNumber())) {
            throw new DuplicateResourceException("Ya existe la cuenta " + command.accountNumber());
        }
    }

    private static void throwExceptionIfUserIsInactive(OpenAccountCommand command, Customer customer) throws BusinessRuleException {
        if (!customer.isOperational()) {
            throw new BusinessRuleException("El cliente " + command.customerId() + " está inactivo");
        }
    }
}
