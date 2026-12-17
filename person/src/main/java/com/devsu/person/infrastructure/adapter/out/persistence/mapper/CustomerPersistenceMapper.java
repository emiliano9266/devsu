package com.devsu.person.infrastructure.adapter.out.persistence.mapper;

import com.devsu.person.domain.model.Customer;
import com.devsu.person.infrastructure.adapter.out.persistence.entity.CustomerEntity;
import org.springframework.stereotype.Component;

@Component
public class CustomerPersistenceMapper {
    public Customer toDomain(CustomerEntity e) {
        return Customer.restore(e.getId(), e.getCustomerId(), e.getName(), e.getGender(), e.getAge(),
                e.getIdentification(), e.getAddress(), e.getPhone(), e.getPassword(), e.getStatus());
    }

    public CustomerEntity copyToEntity(Customer c, CustomerEntity e) {
        e.setCustomerId(c.getCustomerId());
        e.setName(c.getName());
        e.setGender(c.getGender());
        e.setAge(c.getAge());
        e.setIdentification(c.getIdentification());
        e.setAddress(c.getAddress());
        e.setPhone(c.getPhone());
        e.setPassword(c.getPassword());
        e.setStatus(c.getStatus());
        return e;
    }
}
