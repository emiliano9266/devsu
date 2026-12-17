package com.devsu.person.application.port.in;

import com.devsu.person.domain.model.Customer;
import com.devsu.person.domain.model.PageResult;

public interface CustomerUseCase {
    Customer create(CreateCustomerCommand command);

    Customer getByCustomerId(String customerId);

    PageResult<Customer> list(int page, int size);

    Customer update(String customerId, UpdateCustomerCommand command);

    Customer patch(String customerId, PatchCustomerCommand command);

    void delete(String customerId);
}
