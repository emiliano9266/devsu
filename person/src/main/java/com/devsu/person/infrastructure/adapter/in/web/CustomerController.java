package com.devsu.person.infrastructure.adapter.in.web;

import com.devsu.person.application.port.in.CustomerUseCase;
import com.devsu.person.domain.model.Customer;
import com.devsu.person.infrastructure.adapter.in.web.dto.CreateCustomerRequest;
import com.devsu.person.infrastructure.adapter.in.web.dto.CustomerResponse;
import com.devsu.person.infrastructure.adapter.in.web.dto.PageResponse;
import com.devsu.person.infrastructure.adapter.in.web.dto.PatchCustomerRequest;
import com.devsu.person.infrastructure.adapter.in.web.dto.UpdateCustomerRequest;
import com.devsu.person.infrastructure.adapter.in.web.mapper.CustomerWebMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Validated
@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerUseCase customerUseCase;
    private final CustomerWebMapper mapper;

    @GetMapping
    public PageResponse<CustomerResponse> list(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return PageResponse.from(customerUseCase.list(page, size).map(mapper::toResponse));
    }

    @GetMapping("/{customerId}")
    public CustomerResponse get(@PathVariable String customerId) {
        return mapper.toResponse(customerUseCase.getByCustomerId(customerId));
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CreateCustomerRequest request) {
        Customer created = customerUseCase.create(mapper.toCommand(request));
        var location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{customerId}").buildAndExpand(created.getCustomerId()).toUri();
        return ResponseEntity.created(location).body(mapper.toResponse(created));
    }

    @PutMapping("/{customerId}")
    public CustomerResponse update(@PathVariable String customerId,
                                   @Valid @RequestBody UpdateCustomerRequest request) {
        return mapper.toResponse(customerUseCase.update(customerId, mapper.toCommand(request)));
    }

    @PatchMapping("/{customerId}")
    public CustomerResponse patch(@PathVariable String customerId,
                                  @Valid @RequestBody PatchCustomerRequest request) {
        return mapper.toResponse(customerUseCase.patch(customerId, mapper.toCommand(request)));
    }

    @DeleteMapping("/{customerId}")
    public ResponseEntity<Void> delete(@PathVariable String customerId) {
        customerUseCase.delete(customerId);
        return ResponseEntity.noContent().build();
    }
}
