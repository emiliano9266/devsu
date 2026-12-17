package com.devsu.account.application.port.out;

import com.devsu.account.domain.model.Customer;

import java.util.Optional;

public interface CustomerRepositoryPort {
    Customer save(Customer customer);

    Optional<Customer> findById(String customerId);
}
