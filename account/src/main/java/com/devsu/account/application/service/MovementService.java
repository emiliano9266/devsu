package com.devsu.account.application.service;

import com.devsu.account.application.port.in.CorrectMovementCommand;
import com.devsu.account.application.port.in.MovementUseCase;
import com.devsu.account.application.port.in.RegisterMovementCommand;
import com.devsu.account.application.port.out.AccountRepositoryPort;
import com.devsu.account.application.port.out.CustomerRepositoryPort;
import com.devsu.account.application.port.out.MovementRepositoryPort;
import com.devsu.account.domain.exception.BusinessRuleException;
import com.devsu.account.domain.exception.ResourceNotFoundException;
import com.devsu.account.domain.model.Account;
import com.devsu.account.domain.model.Customer;
import com.devsu.account.domain.model.Movement;
import com.devsu.account.domain.model.PageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

@Slf4j
@RequiredArgsConstructor
public class MovementService implements MovementUseCase {
    private final AccountRepositoryPort accountRepository;
    private final MovementRepositoryPort movementRepository;
    private final CustomerRepositoryPort customerRepository;
    private final Clock clock;

    @Override
    @Transactional
    public Movement register(RegisterMovementCommand command) {
        Account account = lockAccount(command.accountNumber());

        checkIfCustomerIsActive(account);

        Movement movement = account.registerMovement(command.amount(),
                LocalDateTime.now(clock));
        accountRepository.save(account);
        Movement saved = movementRepository.save(movement);
        log.info("Movement {} of {} on account {}, balance {}", saved.getMovementType(), saved.getAmount(),
                account.getAccountNumber(), saved.getBalance());
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Movement getById(Long id) {
        return find(id);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<Movement> list(String accountNumber, int page, int size) {
        return movementRepository.findAll(accountNumber, page, size);
    }

    @Override
    @Transactional
    public Movement correct(Long id, CorrectMovementCommand command) {
        Movement movement = find(id);
        Account account = lockAccount(movement.getAccountNumber());
        Long lastId = movementRepository.findLastByAccountId(account.getId()).map(Movement::getId).orElse(null);
        if (!id.equals(lastId)) {
            throw new BusinessRuleException("Solo se puede corregir el último movimiento de la cuenta");
        }
        account.correctLastMovement(movement, command.amount());
        accountRepository.save(account);
        return movementRepository.save(movement);
    }

    private Account lockAccount(String accountNumber) {
        return accountRepository.findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta", accountNumber));
    }

    private Movement find(Long id) {
        return movementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento", id));
    }

    private void checkIfCustomerIsActive(Account account) {
        customerRepository.findById(account.getCustomerId())
                .filter(Customer::isOperational)
                .orElseThrow(() -> new BusinessRuleException("El cliente " + account.getCustomerId()
                        + " no está activo"));
    }
}
