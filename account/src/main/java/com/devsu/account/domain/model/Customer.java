package com.devsu.account.domain.model;

import lombok.Getter;

@Getter
public class Customer {
    private final String customerId;
    private String name;
    private Boolean status;
    private Boolean deleted;

    private Customer(String customerId, String name, Boolean status, Boolean deleted) {
        this.customerId = customerId;
        this.name = name;
        this.status = status;
        this.deleted = deleted;
    }

    public static Customer create(String customerId, String name, boolean status) {
        return new Customer(customerId, name, status, false);
    }

    public static Customer restore(String customerId, String name, Boolean status, Boolean deleted) {
        return new Customer(customerId, name, status, deleted);
    }

    public void apply(String name, boolean status) {
        this.name = name;
        this.status = status;
    }

    public void markDeleted() {
        this.deleted = true;
        this.status = false;
    }

    public boolean isOperational() {
        return Boolean.TRUE.equals(status) && !Boolean.TRUE.equals(deleted);
    }
}
