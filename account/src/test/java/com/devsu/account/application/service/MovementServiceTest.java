package com.devsu.account.application.service;

import com.devsu.account.application.port.in.RegisterMovementCommand;
import com.devsu.account.application.port.out.AccountRepositoryPort;
import com.devsu.account.application.port.out.CustomerRepositoryPort;
import com.devsu.account.application.port.out.MovementRepositoryPort;
import com.devsu.account.domain.exception.BusinessRuleException;
import com.devsu.account.domain.exception.InsufficientBalanceException;
import com.devsu.account.domain.exception.ResourceNotFoundException;
import com.devsu.account.domain.model.Account;
import com.devsu.account.domain.model.AccountType;
import com.devsu.account.domain.model.Customer;
import com.devsu.account.domain.model.Movement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovementServiceTest {
    @Mock
    private AccountRepositoryPort accountRepository;
    @Mock
    private MovementRepositoryPort movementRepository;
    @Mock
    private CustomerRepositoryPort customerRepository;

    private MovementService service;
    private final Clock clock = Clock.fixed(Instant.parse("2022-02-10T15:00:00Z"), ZoneOffset.UTC);

    @BeforeEach
    void setUp() {
        service = new MovementService(accountRepository, movementRepository, customerRepository, clock);
    }

    private void givenAccount(String balance, boolean customerActive) {
        Account account = Account.restore(1L, "225487", AccountType.CHECKING, new BigDecimal(balance),
                new BigDecimal(balance), true, "mmontalvo");
        when(accountRepository.findByAccountNumberForUpdate("225487")).thenReturn(Optional.of(account));
        when(customerRepository.findById("mmontalvo")).thenReturn(Optional.of(
                Customer.create("mmontalvo", "Marianela Montalvo", customerActive)));
    }

    @Test
    void insufficientBalanceDoesNotPersistMovement() {
        givenAccount("0", true);

        assertThatThrownBy(() -> service.register(new RegisterMovementCommand("225487", new BigDecimal("-10"))))
                .isInstanceOf(InsufficientBalanceException.class);
        verify(movementRepository, never()).save(any());
        verify(accountRepository, never()).save(any());
    }

    @Test
    void unknownAccount() {
        when(accountRepository.findByAccountNumberForUpdate("999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.register(new RegisterMovementCommand("999", BigDecimal.TEN)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void inactiveCustomerCannotOperate() {
        givenAccount("10", false);

        assertThatThrownBy(() -> service.register(new RegisterMovementCommand("225487", BigDecimal.ONE)))
                .isInstanceOf(BusinessRuleException.class);
    }
}
