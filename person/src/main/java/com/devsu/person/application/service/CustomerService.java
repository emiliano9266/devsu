package com.devsu.person.application.service;

import com.devsu.person.application.port.in.CreateCustomerCommand;
import com.devsu.person.application.port.in.CustomerUseCase;
import com.devsu.person.application.port.in.PatchCustomerCommand;
import com.devsu.person.application.port.in.UpdateCustomerCommand;
import com.devsu.person.application.port.out.CustomerEventPublisherPort;
import com.devsu.person.application.port.out.CustomerRepositoryPort;
import com.devsu.person.application.port.out.PasswordHasherPort;
import com.devsu.person.domain.event.CustomerEvent;
import com.devsu.person.domain.event.CustomerEventType;
import com.devsu.person.domain.exception.DuplicateResourceException;
import com.devsu.person.domain.exception.ResourceNotFoundException;
import com.devsu.person.domain.model.Customer;
import com.devsu.person.domain.model.PageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.UUID;

import static java.util.Objects.requireNonNullElse;

@Slf4j
@RequiredArgsConstructor
public class CustomerService implements CustomerUseCase {
    private final CustomerRepositoryPort customerRepository;
    private final PasswordHasherPort passwordHasher;
    private final CustomerEventPublisherPort eventPublisher;

    @Override
    @Transactional
    public Customer create(CreateCustomerCommand command) {
        String customerId = (command.customerId() == null || command.customerId().isBlank())
                ? UUID.randomUUID().toString()
                : command.customerId().trim();

        if (customerRepository.existsByCustomerId(customerId)) {
            throw new DuplicateResourceException("Ya existe un cliente con customerId " + customerId);
        }
        ensureUniqueIdentification(command.identification());

        Customer customer = Customer.create(customerId, command.name(), command.gender(), command.age(),
                command.identification(), command.address(), command.phone(),
                passwordHasher.hash(command.password()), command.status());

        Customer saved = customerRepository.save(customer);
        eventPublisher.publish(CustomerEvent.of(CustomerEventType.CUSTOMER_CREATED, saved));
        log.info("Customer created: {}", saved.getCustomerId());
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Customer getByCustomerId(String customerId) {
        return find(customerId);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<Customer> list(int page, int size) {
        return customerRepository.findAll(page, size);
    }

    @Override
    @Transactional
    public Customer update(String customerId, UpdateCustomerCommand command) {
        Customer customer = find(customerId);

        if (!Objects.equals(customer.getIdentification(), command.identification())) {
            ensureUniqueIdentification(command.identification());
        }

        customer.updatePersonalData(command.name(), command.gender(), command.age(), command.identification(),
                command.address(), command.phone());

        if (command.password() != null) {
            customer.changePassword(passwordHasher.hash(command.password()));
        }

        customer.changeStatus(command.status());
        return saveAndNotify(customer);
    }

    @Override
    @Transactional
    public Customer patch(String customerId, PatchCustomerCommand command) {
        Customer customer = find(customerId);
        if (command.identification() != null
                && !Objects.equals(customer.getIdentification(), command.identification())) {
            ensureUniqueIdentification(command.identification());
        }
        customer.updatePersonalData(
                requireNonNullElse(command.name(), customer.getName()),
                requireNonNullElse(command.gender(), customer.getGender()),
                requireNonNullElse(command.age(), customer.getAge()),
                requireNonNullElse(command.identification(), customer.getIdentification()),
                requireNonNullElse(command.address(), customer.getAddress()),
                requireNonNullElse(command.phone(), customer.getPhone()));
        if (command.password() != null) {
            customer.changePassword(passwordHasher.hash(command.password()));
        }
        if (command.status() != null) {
            customer.changeStatus(command.status());
        }
        return saveAndNotify(customer);
    }

    @Override
    @Transactional
    public void delete(String customerId) {
        Customer customer = find(customerId);
        customerRepository.deleteByCustomerId(customerId);
        eventPublisher.publish(CustomerEvent.of(CustomerEventType.CUSTOMER_DELETED, customer));
        log.info("Customer deleted: {}", customerId);
    }

    private Customer saveAndNotify(Customer customer) {
        Customer saved = customerRepository.save(customer);
        eventPublisher.publish(CustomerEvent.of(CustomerEventType.CUSTOMER_UPDATED, saved));
        return saved;
    }

    private Customer find(String customerId) {
        return customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", customerId));
    }

    private void ensureUniqueIdentification(String identification) {
        if (customerRepository.existsByIdentification(identification)) {
            throw new DuplicateResourceException("Ya existe un cliente con identificación " + identification);
        }
    }
}
