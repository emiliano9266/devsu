package com.devsu.account.infrastructure.adapter.in.web.dto;

import com.devsu.account.domain.model.MovementType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MovementResponse(
        Long id,
        LocalDateTime date,
        String accountNumber,
        MovementType movementType,
        BigDecimal amount,
        BigDecimal previousBalance,
        BigDecimal balance) {
}
