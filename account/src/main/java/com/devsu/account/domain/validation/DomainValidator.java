package com.devsu.account.domain.validation;

import com.devsu.account.domain.exception.BusinessRuleException;

public final class DomainValidator {

    private DomainValidator() {
    }

    public static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw missing(field);
        }
        return value.trim();
    }

    public static <T> T requireNonNull(T value, String field) {
        if (value == null) {
            throw missing(field);
        }
        return value;
    }

    private static BusinessRuleException missing(String field) {
        return new BusinessRuleException("El campo '" + field + "' es obligatorio");
    }
}
