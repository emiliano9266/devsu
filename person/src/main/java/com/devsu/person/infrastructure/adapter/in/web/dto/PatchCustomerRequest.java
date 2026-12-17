package com.devsu.person.infrastructure.adapter.in.web.dto;

import com.devsu.person.domain.model.Gender;
import com.devsu.person.domain.model.Person;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PatchCustomerRequest(
        @Size(min = 1, max = 100) String name,
        Gender gender,
        @Min(Person.MIN_AGE) @Max(Person.MAX_AGE) Integer age,
        @Size(min = 1, max = 20) String identification,
        @Size(min = 1, max = 200) String address,
        @Pattern(regexp = "^[0-9+\\- ]{6,20}$", message = "formato de teléfono inválido") String phone,
        @Size(min = 4, max = 64) String password,
        Boolean status) {
}
