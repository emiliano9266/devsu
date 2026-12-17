package com.devsu.account.domain.model;

import java.math.BigDecimal;

public enum MovementType {
    DEPOSIT,
    WITHDRAWAL;

    public static MovementType fromAmount(BigDecimal amount) {
        return amount.signum() >= 0 ? DEPOSIT : WITHDRAWAL;
    }
}
