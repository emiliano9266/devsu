package com.devsu.account.infrastructure.adapter.in.web.dto;

import com.devsu.account.domain.model.AccountType;
import jakarta.validation.constraints.NotNull;

public record UpdateAccountRequest(@NotNull AccountType accountType, @NotNull Boolean status) {
}
