package com.devsu.account.infrastructure.adapter.in.web.dto;

import com.devsu.account.domain.model.AccountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record OpenAccountRequest(
        @NotBlank @Pattern(regexp = "^[0-9]{6,20}$", message = "debe tener entre 6 y 20 dígitos") String accountNumber,
        @NotNull AccountType accountType,
        @NotNull @DecimalMin("0.00") @Digits(integer = 13, fraction = 2) BigDecimal initialBalance,
        Boolean status,
        @NotBlank @Size(max = 50) String customerId) {
}
