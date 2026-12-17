package com.devsu.account.infrastructure.config;

import com.devsu.account.application.port.in.AccountStatementUseCase;
import com.devsu.account.application.port.in.AccountUseCase;
import com.devsu.account.application.port.in.MovementUseCase;
import com.devsu.account.application.port.in.SyncCustomerUseCase;
import com.devsu.account.application.port.out.AccountRepositoryPort;
import com.devsu.account.application.port.out.CustomerRepositoryPort;
import com.devsu.account.application.port.out.MovementRepositoryPort;
import com.devsu.account.application.service.AccountService;
import com.devsu.account.application.service.AccountStatementService;
import com.devsu.account.application.service.CustomerSyncService;
import com.devsu.account.application.service.MovementService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class BeanConfig {
    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    AccountUseCase accountUseCase(AccountRepositoryPort accounts, CustomerRepositoryPort customers) {
        return new AccountService(accounts, customers);
    }

    @Bean
    MovementUseCase movementUseCase(AccountRepositoryPort accounts, MovementRepositoryPort movements,
                                    CustomerRepositoryPort customers, Clock clock) {
        return new MovementService(accounts, movements, customers, clock);
    }

    @Bean
    AccountStatementUseCase accountStatementUseCase(CustomerRepositoryPort customers,
                                                    AccountRepositoryPort accounts,
                                                    MovementRepositoryPort movements) {
        return new AccountStatementService(customers, accounts, movements);
    }

    @Bean
    SyncCustomerUseCase syncCustomerUseCase(CustomerRepositoryPort customers, AccountRepositoryPort accounts) {
        return new CustomerSyncService(customers, accounts);
    }
}
