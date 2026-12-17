package com.devsu.account.domain.model;

import com.devsu.account.domain.exception.BusinessRuleException;
import com.devsu.account.domain.exception.InsufficientBalanceException;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static com.devsu.account.domain.validation.DomainValidator.requireNonNull;
import static com.devsu.account.domain.validation.DomainValidator.requireText;

@Getter
public class Account {
    private final Long id;
    private final String accountNumber;
    private AccountType accountType;
    private final BigDecimal initialBalance;
    private BigDecimal availableBalance;
    private Boolean status;
    private final String customerId;

    private Account(Long id, String accountNumber, AccountType accountType, BigDecimal initialBalance,
                    BigDecimal availableBalance, Boolean status, String customerId) {
        this.id = id;
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.initialBalance = initialBalance;
        this.availableBalance = availableBalance;
        this.status = status;
        this.customerId = customerId;
    }

    public static Account open(String accountNumber, AccountType accountType, BigDecimal initialBalance,
                               Boolean status, String customerId) {
        if (initialBalance == null || initialBalance.signum() < 0) {
            throw new BusinessRuleException("El saldo inicial no puede ser negativo");
        }
        return new Account(null, requireText(accountNumber, "accountNumber"),
                requireNonNull(accountType, "accountType"), initialBalance, initialBalance,
                status == null || status, requireText(customerId, "customerId"));
    }

    public static Account restore(Long id, String accountNumber, AccountType accountType, BigDecimal initialBalance,
                                  BigDecimal availableBalance, Boolean status, String customerId) {
        return new Account(id, accountNumber, accountType, initialBalance, availableBalance, status, customerId);
    }

    public Movement registerMovement(BigDecimal amount, LocalDateTime date) {
        ensureActive();
        BigDecimal signedAmount = requireNonZero(amount);
        BigDecimal newBalance = availableBalance.add(signedAmount);
        if (newBalance.signum() < 0) {
            throw new InsufficientBalanceException();
        }
        this.availableBalance = newBalance;
        return Movement.register(this, date, MovementType.fromAmount(signedAmount), signedAmount, newBalance);
    }

    public void correctLastMovement(Movement movement, BigDecimal newAmount) {
        ensureActive();
        BigDecimal signedAmount = requireNonZero(newAmount);
        BigDecimal newBalance = availableBalance.subtract(movement.getAmount()).add(signedAmount);
        if (newBalance.signum() < 0) {
            throw new InsufficientBalanceException();
        }
        this.availableBalance = newBalance;
        movement.correct(MovementType.fromAmount(signedAmount), signedAmount, newBalance);
    }

    public void update(AccountType accountType, Boolean status) {
        if (accountType != null) {
            this.accountType = accountType;
        }
        if (status != null) {
            this.status = status;
        }
    }

    public void deactivate() {
        this.status = false;
    }

    public boolean isActive() {
        return Boolean.TRUE.equals(status);
    }

    private void ensureActive() {
        if (!isActive()) {
            throw new BusinessRuleException("La cuenta " + accountNumber + " está inactiva");
        }
    }

    private static BigDecimal requireNonZero(BigDecimal amount) {
        if (amount == null || amount.signum() == 0) {
            throw new BusinessRuleException("El valor del movimiento debe ser distinto de cero");
        }
        return amount;
    }
}
