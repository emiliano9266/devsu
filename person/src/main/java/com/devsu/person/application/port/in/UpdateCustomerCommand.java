package com.devsu.person.application.port.in;

import com.devsu.person.domain.model.Gender;

public record UpdateCustomerCommand(String name, Gender gender, Integer age, String identification,
                                    String address, String phone, String password, Boolean status) {
}
