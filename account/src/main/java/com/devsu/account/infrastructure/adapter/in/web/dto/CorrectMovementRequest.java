package com.devsu.account.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CorrectMovementRequest(
        @NotNull @Digits(integer = 13, fraction = 2) BigDecimal amount) {
}
