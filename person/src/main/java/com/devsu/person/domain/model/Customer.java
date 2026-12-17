package com.devsu.person.domain.model;

import lombok.Getter;

import static com.devsu.person.domain.validation.DomainValidator.requireText;

@Getter
public class Customer extends Person {
    private final String customerId;
    private String password;
    private Boolean status;

    private Customer(Long id, String customerId, String name, Gender gender, Integer age, String identification,
                     String address, String phone, String passwordHash, Boolean status) {
        super(id, name, gender, age, identification, address, phone);
        this.customerId = requireText(customerId, "customerId");
        this.password = requireText(passwordHash, "password");
        this.status = status == null || status;
    }

    public static Customer create(String customerId, String name, Gender gender, Integer age, String identification,
                                  String address, String phone, String passwordHash, Boolean status) {
        return new Customer(null, customerId, name, gender, age, identification, address, phone, passwordHash,
                status);
    }

    public static Customer restore(Long id, String customerId, String name, Gender gender, Integer age,
                                   String identification, String address, String phone, String passwordHash,
                                   Boolean status) {
        return new Customer(id, customerId, name, gender, age, identification, address, phone, passwordHash,
                status);
    }

    public void changePassword(String newPasswordHash) {
        this.password = requireText(newPasswordHash, "password");
    }

    public void changeStatus(boolean active) {
        this.status = active;
    }

    public boolean isActive() {
        return Boolean.TRUE.equals(status);
    }
}
