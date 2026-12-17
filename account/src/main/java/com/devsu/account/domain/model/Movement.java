package com.devsu.account.domain.model;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
public class Movement {
    private final Long id;
    private final LocalDateTime date;
    private MovementType movementType;
    private BigDecimal amount;
    private BigDecimal balance;
    private final Long accountId;
    private final String accountNumber;

    private Movement(Long id, LocalDateTime date, MovementType movementType, BigDecimal amount, BigDecimal balance,
                     Long accountId, String accountNumber) {
        this.id = id;
        this.date = date;
        this.movementType = movementType;
        this.amount = amount;
        this.balance = balance;
        this.accountId = accountId;
        this.accountNumber = accountNumber;
    }

    static Movement register(Account account, LocalDateTime date, MovementType type, BigDecimal amount,
                             BigDecimal balance) {
        return new Movement(null, date, type, amount, balance, account.getId(), account.getAccountNumber());
    }

    public static Movement restore(Long id, LocalDateTime date, MovementType type, BigDecimal amount,
                                   BigDecimal balance, Long accountId, String accountNumber) {
        return new Movement(id, date, type, amount, balance, accountId, accountNumber);
    }

    void correct(MovementType type, BigDecimal amount, BigDecimal balance) {
        this.movementType = type;
        this.amount = amount;
        this.balance = balance;
    }

    public BigDecimal getPreviousBalance() {
        return balance.subtract(amount);
    }
}
