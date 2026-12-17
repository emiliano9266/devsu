package com.devsu.person.infrastructure.adapter.in.web.dto;

import com.devsu.person.domain.model.Gender;

public record CustomerResponse(
        Long id,
        String customerId,
        String name,
        Gender gender,
        Integer age,
        String identification,
        String address,
        String phone,
        Boolean status) {
}
