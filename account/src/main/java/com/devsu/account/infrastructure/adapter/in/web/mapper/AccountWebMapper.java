package com.devsu.account.infrastructure.adapter.in.web.mapper;

import com.devsu.account.application.port.in.AccountStatement;
import com.devsu.account.application.port.in.AccountStatement.AccountSummary;
import com.devsu.account.application.port.in.CorrectMovementCommand;
import com.devsu.account.application.port.in.OpenAccountCommand;
import com.devsu.account.application.port.in.RegisterMovementCommand;
import com.devsu.account.application.port.in.UpdateAccountCommand;
import com.devsu.account.domain.model.Account;
import com.devsu.account.domain.model.Movement;
import com.devsu.account.infrastructure.adapter.in.web.dto.AccountResponse;
import com.devsu.account.infrastructure.adapter.in.web.dto.AccountStatementResponse;
import com.devsu.account.infrastructure.adapter.in.web.dto.AccountStatementResponse.AccountDetail;
import com.devsu.account.infrastructure.adapter.in.web.dto.AccountStatementResponse.CustomerInfo;
import com.devsu.account.infrastructure.adapter.in.web.dto.AccountStatementResponse.MovementDetail;
import com.devsu.account.infrastructure.adapter.in.web.dto.AccountStatementResponse.MovementLine;
import com.devsu.account.infrastructure.adapter.in.web.dto.CorrectMovementRequest;
import com.devsu.account.infrastructure.adapter.in.web.dto.MovementResponse;
import com.devsu.account.infrastructure.adapter.in.web.dto.OpenAccountRequest;
import com.devsu.account.infrastructure.adapter.in.web.dto.PatchAccountRequest;
import com.devsu.account.infrastructure.adapter.in.web.dto.RegisterMovementRequest;
import com.devsu.account.infrastructure.adapter.in.web.dto.UpdateAccountRequest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AccountWebMapper {
    public OpenAccountCommand toCommand(OpenAccountRequest r) {
        return new OpenAccountCommand(r.accountNumber(), r.accountType(), r.initialBalance(), r.status(),
                r.customerId());
    }

    public UpdateAccountCommand toCommand(UpdateAccountRequest r) {
        return new UpdateAccountCommand(r.accountType(), r.status());
    }

    public UpdateAccountCommand toCommand(PatchAccountRequest r) {
        return new UpdateAccountCommand(r.accountType(), r.status());
    }

    public RegisterMovementCommand toCommand(RegisterMovementRequest r) {
        return new RegisterMovementCommand(r.accountNumber(), r.amount());
    }

    public CorrectMovementCommand toCommand(CorrectMovementRequest r) {
        return new CorrectMovementCommand(r.amount());
    }

    public AccountResponse toResponse(Account a) {
        return new AccountResponse(a.getId(), a.getAccountNumber(), a.getAccountType(), a.getInitialBalance(),
                a.getAvailableBalance(), a.getStatus(), a.getCustomerId());
    }

    public MovementResponse toResponse(Movement m) {
        return new MovementResponse(m.getId(), m.getDate(), m.getAccountNumber(), m.getMovementType(),
                m.getAmount(), m.getPreviousBalance(), m.getBalance());
    }

    public AccountStatementResponse toResponse(AccountStatement statement) {
        String customerName = statement.customer().getName();
        List<AccountDetail> accounts = statement.accounts().stream().map(this::toAccountDetail).toList();
        List<MovementLine> details = statement.accounts().stream()
                .flatMap(summary -> summary.movements().stream()
                        .map(m -> toMovementLine(customerName, summary.account(), m)))
                .toList();
        return new AccountStatementResponse(
                new CustomerInfo(statement.customer().getCustomerId(), customerName),
                statement.range().start(), statement.range().end(), accounts, details);
    }

    private AccountDetail toAccountDetail(AccountSummary summary) {
        Account a = summary.account();
        List<MovementDetail> movements = summary.movements().stream()
                .map(m -> new MovementDetail(m.getId(), m.getDate(), m.getMovementType(), m.getAmount(),
                        m.getPreviousBalance(), m.getBalance()))
                .toList();
        return new AccountDetail(a.getAccountNumber(), a.getAccountType(), a.getInitialBalance(),
                a.getAvailableBalance(), a.getStatus(), summary.totalCredits(), summary.totalDebits(), movements);
    }

    private MovementLine toMovementLine(String customerName, Account a, Movement m) {
        return new MovementLine(m.getDate().toLocalDate(), customerName, a.getAccountNumber(), a.getAccountType(),
                m.getPreviousBalance(), a.getStatus(), m.getAmount(), m.getBalance());
    }
}
