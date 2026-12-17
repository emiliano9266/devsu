package com.devsu.account.infrastructure.adapter.out.persistence;

import com.devsu.account.application.port.out.AccountRepositoryPort;
import com.devsu.account.domain.exception.ResourceNotFoundException;
import com.devsu.account.domain.model.Account;
import com.devsu.account.domain.model.PageResult;
import com.devsu.account.infrastructure.adapter.out.persistence.entity.AccountEntity;
import com.devsu.account.infrastructure.adapter.out.persistence.mapper.AccountPersistenceMapper;
import com.devsu.account.infrastructure.adapter.out.persistence.repository.SpringDataAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AccountPersistenceAdapter implements AccountRepositoryPort {
    private final SpringDataAccountRepository repository;
    private final AccountPersistenceMapper mapper;

    @Override
    public Account save(Account account) {
        AccountEntity entity = account.getId() == null
                ? new AccountEntity()
                : repository.findById(account.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta", account.getAccountNumber()));
        return mapper.toDomain(repository.save(mapper.copyToEntity(account, entity)));
    }

    @Override
    public Optional<Account> findByAccountNumber(String accountNumber) {
        return repository.findByAccountNumber(accountNumber).map(mapper::toDomain);
    }

    @Override
    public Optional<Account> findByAccountNumberForUpdate(String accountNumber) {
        return repository.findForUpdate(accountNumber).map(mapper::toDomain);
    }

    @Override
    public PageResult<Account> findAll(String customerId, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by("accountNumber"));
        var result = customerId == null ? repository.findAll(pageable)
                : repository.findByCustomerId(customerId, pageable);
        return mapper.toPageResult(result, mapper::toDomain);
    }

    @Override
    public List<Account> findByCustomerId(String customerId) {
        return repository.findByCustomerIdOrderByAccountNumber(customerId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsByAccountNumber(String accountNumber) {
        return repository.existsByAccountNumber(accountNumber);
    }
}
