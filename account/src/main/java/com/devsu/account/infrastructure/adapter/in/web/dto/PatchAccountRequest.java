package com.devsu.account.infrastructure.adapter.in.web.dto;

import com.devsu.account.domain.model.AccountType;

public record PatchAccountRequest(AccountType accountType, Boolean status) {
}
