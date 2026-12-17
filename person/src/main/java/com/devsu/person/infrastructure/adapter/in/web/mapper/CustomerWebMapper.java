package com.devsu.person.infrastructure.adapter.in.web.mapper;

import com.devsu.person.application.port.in.CreateCustomerCommand;
import com.devsu.person.application.port.in.PatchCustomerCommand;
import com.devsu.person.application.port.in.UpdateCustomerCommand;
import com.devsu.person.domain.model.Customer;
import com.devsu.person.infrastructure.adapter.in.web.dto.CreateCustomerRequest;
import com.devsu.person.infrastructure.adapter.in.web.dto.CustomerResponse;
import com.devsu.person.infrastructure.adapter.in.web.dto.PatchCustomerRequest;
import com.devsu.person.infrastructure.adapter.in.web.dto.UpdateCustomerRequest;
import org.springframework.stereotype.Component;

@Component
public class CustomerWebMapper {
    public CreateCustomerCommand toCommand(CreateCustomerRequest r) {
        return new CreateCustomerCommand(r.customerId(), r.name(), r.gender(), r.age(), r.identification(),
                r.address(), r.phone(), r.password(), r.status());
    }

    public UpdateCustomerCommand toCommand(UpdateCustomerRequest r) {
        return new UpdateCustomerCommand(r.name(), r.gender(), r.age(), r.identification(), r.address(),
                r.phone(), r.password(), r.status());
    }

    public PatchCustomerCommand toCommand(PatchCustomerRequest r) {
        return new PatchCustomerCommand(r.name(), r.gender(), r.age(), r.identification(), r.address(),
                r.phone(), r.password(), r.status());
    }

    public CustomerResponse toResponse(Customer c) {
        return new CustomerResponse(c.getId(), c.getCustomerId(), c.getName(), c.getGender(), c.getAge(),
                c.getIdentification(), c.getAddress(), c.getPhone(), c.getStatus());
    }
}
