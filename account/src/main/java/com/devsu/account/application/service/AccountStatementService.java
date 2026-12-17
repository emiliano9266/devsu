package com.devsu.account.application.service;

import com.devsu.account.application.port.in.AccountStatement;
import com.devsu.account.application.port.in.AccountStatement.AccountSummary;
import com.devsu.account.application.port.in.AccountStatementUseCase;
import com.devsu.account.application.port.out.AccountRepositoryPort;
import com.devsu.account.application.port.out.CustomerRepositoryPort;
import com.devsu.account.application.port.out.MovementRepositoryPort;
import com.devsu.account.domain.exception.ResourceNotFoundException;
import com.devsu.account.domain.model.Account;
import com.devsu.account.domain.model.Customer;
import com.devsu.account.domain.model.DateRange;
import com.devsu.account.domain.model.Movement;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class AccountStatementService implements AccountStatementUseCase {
    private final CustomerRepositoryPort customerRepository;
    private final AccountRepositoryPort accountRepository;
    private final MovementRepositoryPort movementRepository;

    @Override
    @Transactional(readOnly = true)
    public AccountStatement generate(String customerId, DateRange range) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", customerId));

        List<Account> accounts = accountRepository.findByCustomerId(customerId);
        List<Long> ids = accounts.stream().map(Account::getId).toList();
        Map<Long, List<Movement>> movementsByAccount = ids.isEmpty() ? Map.of()
                : movementRepository.findByAccountIdsAndDate(ids, range.startInclusive(), range.endExclusive())
                .stream().collect(Collectors.groupingBy(Movement::getAccountId));

        List<AccountSummary> summaries = accounts.stream()
                .map(account -> summarize(account, movementsByAccount.getOrDefault(account.getId(), List.of())))
                .toList();
        return new AccountStatement(customer, range, summaries);
    }

    private AccountSummary summarize(Account account, List<Movement> movements) {
        return new AccountSummary(account, movements,
                sum(movements, amount -> amount.signum() > 0),
                sum(movements, amount -> amount.signum() < 0));
    }

    private static BigDecimal sum(List<Movement> movements, Predicate<BigDecimal> filter) {
        return movements.stream().map(Movement::getAmount).filter(filter).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
