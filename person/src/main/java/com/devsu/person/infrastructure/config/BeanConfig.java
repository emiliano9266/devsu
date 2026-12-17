package com.devsu.person.infrastructure.config;

import com.devsu.person.application.port.in.CustomerUseCase;
import com.devsu.person.application.port.out.CustomerEventPublisherPort;
import com.devsu.person.application.port.out.CustomerRepositoryPort;
import com.devsu.person.application.port.out.PasswordHasherPort;
import com.devsu.person.application.service.CustomerService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {
    @Bean
    CustomerUseCase customerUseCase(CustomerRepositoryPort repository, PasswordHasherPort passwordHasher,
                                    CustomerEventPublisherPort eventPublisher) {
        return new CustomerService(repository, passwordHasher, eventPublisher);
    }
}
