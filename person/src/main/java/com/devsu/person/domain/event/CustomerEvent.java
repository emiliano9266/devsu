package com.devsu.person.domain.event;

import com.devsu.person.domain.model.Customer;

public record CustomerEvent(
        CustomerEventType type,
        String customerId,
        String name,
        boolean status) {
    public static CustomerEvent of(CustomerEventType type, Customer customer) {
        boolean active = type != CustomerEventType.CUSTOMER_DELETED && customer.isActive();
        return new CustomerEvent(type, customer.getCustomerId(), customer.getName(), active);
    }
}
