package com.devsu.person.application.port.out;

import com.devsu.person.domain.model.Customer;
import com.devsu.person.domain.model.PageResult;

import java.util.Optional;

public interface CustomerRepositoryPort {
    Customer save(Customer customer);

    Optional<Customer> findByCustomerId(String customerId);

    PageResult<Customer> findAll(int page, int size);

    boolean existsByCustomerId(String customerId);

    boolean existsByIdentification(String identification);

    void deleteByCustomerId(String customerId);
}
