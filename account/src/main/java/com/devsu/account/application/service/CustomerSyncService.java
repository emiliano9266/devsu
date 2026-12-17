package com.devsu.account.application.service;

import com.devsu.account.application.port.in.SyncCustomerUseCase;
import com.devsu.account.application.port.out.AccountRepositoryPort;
import com.devsu.account.application.port.out.CustomerRepositoryPort;
import com.devsu.account.domain.model.Customer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
public class CustomerSyncService implements SyncCustomerUseCase {
    private final CustomerRepositoryPort customerRepository;
    private final AccountRepositoryPort accountRepository;

    @Override
    @Transactional
    public void upsert(String customerId, String name, boolean status) {
        Customer customer = customerRepository.findById(customerId)
                .map(existing -> {
                    existing.apply(name, status);
                    return existing;
                })
                .orElseGet(() -> Customer.create(customerId, name, status));
        customerRepository.save(customer);
        log.info("Customer {} synchronized (status={})", customerId, status);
    }

    @Override
    @Transactional
    public void delete(String customerId) {
        customerRepository.findById(customerId).ifPresent(customer -> {
            customer.markDeleted();
            customerRepository.save(customer);
            accountRepository.findByCustomerId(customerId).forEach(account -> {
                account.deactivate();
                accountRepository.save(account);
            });
            log.info("Customer {} deleted: accounts deactivated", customerId);
        });
    }
}
