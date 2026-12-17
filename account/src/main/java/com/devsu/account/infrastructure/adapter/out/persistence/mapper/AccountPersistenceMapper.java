package com.devsu.account.infrastructure.adapter.out.persistence.mapper;

import com.devsu.account.domain.model.Account;
import com.devsu.account.domain.model.Customer;
import com.devsu.account.domain.model.Movement;
import com.devsu.account.domain.model.PageResult;
import com.devsu.account.infrastructure.adapter.out.persistence.entity.AccountEntity;
import com.devsu.account.infrastructure.adapter.out.persistence.entity.CustomerEntity;
import com.devsu.account.infrastructure.adapter.out.persistence.entity.MovementEntity;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.function.Function;

@Component
public class AccountPersistenceMapper {
    public Account toDomain(AccountEntity e) {
        return Account.restore(e.getId(), e.getAccountNumber(), e.getAccountType(), e.getInitialBalance(),
                e.getAvailableBalance(), e.getStatus(), e.getCustomerId());
    }

    public AccountEntity copyToEntity(Account a, AccountEntity e) {
        e.setAccountNumber(a.getAccountNumber());
        e.setAccountType(a.getAccountType());
        e.setInitialBalance(a.getInitialBalance());
        e.setAvailableBalance(a.getAvailableBalance());
        e.setStatus(a.getStatus());
        e.setCustomerId(a.getCustomerId());
        return e;
    }

    public Movement toDomain(MovementEntity e) {
        return Movement.restore(e.getId(), e.getDate(), e.getMovementType(), e.getAmount(), e.getBalance(),
                e.getAccount().getId(), e.getAccount().getAccountNumber());
    }

    public MovementEntity copyToEntity(Movement m, MovementEntity e, AccountEntity account) {
        e.setDate(m.getDate());
        e.setMovementType(m.getMovementType());
        e.setAmount(m.getAmount());
        e.setBalance(m.getBalance());
        e.setAccount(account);
        return e;
    }

    public Customer toDomain(CustomerEntity e) {
        return Customer.restore(e.getCustomerId(), e.getName(), e.getStatus(), e.getDeleted());
    }

    public CustomerEntity copyToEntity(Customer c, CustomerEntity e) {
        e.setCustomerId(c.getCustomerId());
        e.setName(c.getName());
        e.setStatus(c.getStatus());
        e.setDeleted(c.getDeleted());
        return e;
    }

    public <E, D> PageResult<D> toPageResult(Page<E> page, Function<E, D> mapper) {
        return new PageResult<>(page.getContent().stream().map(mapper).toList(), page.getNumber(),
                page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}
