package com.devsu.person.infrastructure.adapter.out.persistence;

import com.devsu.person.application.port.out.CustomerRepositoryPort;
import com.devsu.person.domain.exception.ResourceNotFoundException;
import com.devsu.person.domain.model.Customer;
import com.devsu.person.domain.model.PageResult;
import com.devsu.person.infrastructure.adapter.out.persistence.entity.CustomerEntity;
import com.devsu.person.infrastructure.adapter.out.persistence.mapper.CustomerPersistenceMapper;
import com.devsu.person.infrastructure.adapter.out.persistence.repository.SpringDataCustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CustomerPersistenceAdapter implements CustomerRepositoryPort {
    private final SpringDataCustomerRepository repository;
    private final CustomerPersistenceMapper mapper;

    @Override
    public Customer save(Customer customer) {
        CustomerEntity entity = customer.getId() == null
                ? new CustomerEntity()
                : repository.findById(customer.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", customer.getCustomerId()));
        return mapper.toDomain(repository.save(mapper.copyToEntity(customer, entity)));
    }

    @Override
    public Optional<Customer> findByCustomerId(String customerId) {
        return repository.findByCustomerId(customerId).map(mapper::toDomain);
    }

    @Override
    public PageResult<Customer> findAll(int page, int size) {
        var result = repository.findAll(PageRequest.of(page, size, Sort.by("id")));
        return new PageResult<>(result.getContent().stream().map(mapper::toDomain).toList(), result.getNumber(),
                result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Override
    public boolean existsByCustomerId(String customerId) {
        return repository.existsByCustomerId(customerId);
    }

    @Override
    public boolean existsByIdentification(String identification) {
        return repository.existsByIdentification(identification);
    }

    @Override
    public void deleteByCustomerId(String customerId) {
        repository.findByCustomerId(customerId).ifPresent(repository::delete);
    }
}
