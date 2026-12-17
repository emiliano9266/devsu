package com.devsu.account.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record RegisterMovementRequest(
        @NotBlank String accountNumber,
        @NotNull @Digits(integer = 13, fraction = 2) BigDecimal amount) {
}
