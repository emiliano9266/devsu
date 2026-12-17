package com.devsu.account.infrastructure.adapter.out.persistence.repository;

import com.devsu.account.infrastructure.adapter.out.persistence.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataCustomerRepository extends JpaRepository<CustomerEntity, String> {
}
