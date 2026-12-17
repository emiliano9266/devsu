package com.devsu.account.application.port.in;

import com.devsu.account.domain.model.AccountType;

public record UpdateAccountCommand(AccountType accountType, Boolean status) {
}
