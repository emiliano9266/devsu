package com.devsu.person.infrastructure.adapter.in.web.dto;

import com.devsu.person.domain.model.Gender;
import com.devsu.person.domain.model.Person;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateCustomerRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull Gender gender,
        @NotNull @Min(Person.MIN_AGE) @Max(Person.MAX_AGE) Integer age,
        @NotBlank @Size(max = 20) String identification,
        @NotBlank @Size(max = 200) String address,
        @NotBlank @Pattern(regexp = "^[0-9+\\- ]{6,20}$", message = "formato de teléfono inválido") String phone,
        @Size(min = 4, max = 64) String password,
        @NotNull Boolean status) {
}
