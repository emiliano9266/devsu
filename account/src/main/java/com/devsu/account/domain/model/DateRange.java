package com.devsu.account.domain.model;

import com.devsu.account.domain.exception.InvalidDateRangeException;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record DateRange(LocalDate start, LocalDate end) {
    private static final int MAX_DAYS = 366;

    public DateRange {
        if (start == null || end == null) {
            throw new InvalidDateRangeException("El rango de fechas es obligatorio");
        }
        if (start.isAfter(end)) {
            throw new InvalidDateRangeException("La fecha inicial no puede ser posterior a la final");
        }
        if (start.plusDays(MAX_DAYS).isBefore(end)) {
            throw new InvalidDateRangeException("El rango de fechas no puede superar " + MAX_DAYS + " días");
        }
    }

    public LocalDateTime startInclusive() {
        return start.atStartOfDay();
    }

    public LocalDateTime endExclusive() {
        return end.plusDays(1).atStartOfDay();
    }
}
