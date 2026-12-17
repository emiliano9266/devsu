package com.devsu.person.infrastructure.adapter.out.persistence.repository;

import com.devsu.person.infrastructure.adapter.out.persistence.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SpringDataCustomerRepository extends JpaRepository<CustomerEntity, Long> {
    Optional<CustomerEntity> findByCustomerId(String customerId);

    boolean existsByCustomerId(String customerId);

    boolean existsByIdentification(String identification);
}
