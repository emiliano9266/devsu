package com.devsu.account.infrastructure.adapter.in.web;

import com.devsu.account.application.port.in.AccountStatementUseCase;
import com.devsu.account.domain.exception.InvalidDateRangeException;
import com.devsu.account.domain.model.DateRange;
import com.devsu.account.infrastructure.adapter.in.web.dto.AccountStatementResponse;
import com.devsu.account.infrastructure.adapter.in.web.mapper.AccountWebMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class ReportController {
    private final AccountStatementUseCase accountStatementUseCase;
    private final AccountWebMapper mapper;

    @GetMapping
    public AccountStatementResponse getAccountStatement(
            @RequestParam("fecha") String dateRange,
            @RequestParam("cliente") String customerId) {
        return mapper.toResponse(accountStatementUseCase.generate(customerId, parseDateRange(dateRange)));
    }

    private static DateRange parseDateRange(String value) {
        String[] parts = value.split(",");
        if (value.isBlank() || parts.length > 2) {
            throw new InvalidDateRangeException("Formato de fecha inválido, use yyyy-MM-dd,yyyy-MM-dd");
        }
        try {
            LocalDate start = LocalDate.parse(parts[0].trim());
            LocalDate end = parts.length == 2 ? LocalDate.parse(parts[1].trim()) : start;
            return new DateRange(start, end);
        } catch (DateTimeParseException ex) {
            throw new InvalidDateRangeException("Formato de fecha inválido, use yyyy-MM-dd,yyyy-MM-dd");
        }
    }
}
