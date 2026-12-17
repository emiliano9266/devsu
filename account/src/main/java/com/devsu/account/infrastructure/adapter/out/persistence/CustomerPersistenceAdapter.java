package com.devsu.account.infrastructure.adapter.out.persistence;

import com.devsu.account.application.port.out.CustomerRepositoryPort;
import com.devsu.account.domain.model.Customer;
import com.devsu.account.infrastructure.adapter.out.persistence.entity.CustomerEntity;
import com.devsu.account.infrastructure.adapter.out.persistence.mapper.AccountPersistenceMapper;
import com.devsu.account.infrastructure.adapter.out.persistence.repository.SpringDataCustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CustomerPersistenceAdapter implements CustomerRepositoryPort {
    private final SpringDataCustomerRepository repository;
    private final AccountPersistenceMapper mapper;

    @Override
    public Customer save(Customer customer) {
        CustomerEntity entity = repository.findById(customer.getCustomerId())
                .orElseGet(CustomerEntity::new);
        return mapper.toDomain(repository.save(mapper.copyToEntity(customer, entity)));
    }

    @Override
    public Optional<Customer> findById(String customerId) {
        return repository.findById(customerId).map(mapper::toDomain);
    }
}
