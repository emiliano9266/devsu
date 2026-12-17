package com.devsu.account.infrastructure.adapter.in.web;

import com.devsu.account.application.port.in.AccountUseCase;
import com.devsu.account.domain.model.Account;
import com.devsu.account.infrastructure.adapter.in.web.dto.AccountResponse;
import com.devsu.account.infrastructure.adapter.in.web.dto.OpenAccountRequest;
import com.devsu.account.infrastructure.adapter.in.web.dto.PageResponse;
import com.devsu.account.infrastructure.adapter.in.web.dto.PatchAccountRequest;
import com.devsu.account.infrastructure.adapter.in.web.dto.UpdateAccountRequest;
import com.devsu.account.infrastructure.adapter.in.web.mapper.AccountWebMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Validated
@RestController
@RequestMapping("/api/cuentas")
@RequiredArgsConstructor
public class AccountController {
    private final AccountUseCase accountUseCase;
    private final AccountWebMapper mapper;

    @GetMapping
    public PageResponse<AccountResponse> list(
            @RequestParam(required = false) String customerId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return PageResponse.from(accountUseCase.list(customerId, page, size).map(mapper::toResponse));
    }

    @GetMapping("/{accountNumber}")
    public AccountResponse get(@PathVariable String accountNumber) {
        return mapper.toResponse(accountUseCase.getByAccountNumber(accountNumber));
    }

    @PostMapping
    public ResponseEntity<AccountResponse> open(@Valid @RequestBody OpenAccountRequest request) {
        Account created = accountUseCase.open(mapper.toCommand(request));
        var location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{accountNumber}").buildAndExpand(created.getAccountNumber()).toUri();
        return ResponseEntity.created(location).body(mapper.toResponse(created));
    }

    @PutMapping("/{accountNumber}")
    public AccountResponse update(@PathVariable String accountNumber,
                                  @Valid @RequestBody UpdateAccountRequest request) {
        return mapper.toResponse(accountUseCase.update(accountNumber, mapper.toCommand(request)));
    }

    @PatchMapping("/{accountNumber}")
    public AccountResponse patch(@PathVariable String accountNumber,
                                 @Valid @RequestBody PatchAccountRequest request) {
        return mapper.toResponse(accountUseCase.update(accountNumber, mapper.toCommand(request)));
    }
}
