package com.devsu.person.application.service;

import com.devsu.person.application.port.in.CreateCustomerCommand;
import com.devsu.person.application.port.in.PatchCustomerCommand;
import com.devsu.person.application.port.out.CustomerEventPublisherPort;
import com.devsu.person.application.port.out.CustomerRepositoryPort;
import com.devsu.person.application.port.out.PasswordHasherPort;
import com.devsu.person.domain.event.CustomerEvent;
import com.devsu.person.domain.event.CustomerEventType;
import com.devsu.person.domain.exception.DuplicateResourceException;
import com.devsu.person.domain.exception.ResourceNotFoundException;
import com.devsu.person.domain.model.Customer;
import com.devsu.person.domain.model.Gender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {
    @Mock
    private CustomerRepositoryPort repository;
    @Mock
    private PasswordHasherPort passwordHasher;
    @Mock
    private CustomerEventPublisherPort eventPublisher;

    private CustomerService service;

    @BeforeEach
    void setUp() {
        service = new CustomerService(repository, passwordHasher, eventPublisher);
    }

    private CreateCustomerCommand command() {
        return new CreateCustomerCommand("jlema", "Jose Lema", Gender.MALE, 30, "1712345678",
                "Otavalo sn y principal", "098254785", "1234", true);
    }

    @Test
    void createHashesPasswordAndPublishesEvent() {
        when(passwordHasher.hash("1234")).thenReturn("hashed");
        when(repository.save(any(Customer.class))).thenAnswer(inv -> inv.getArgument(0));

        Customer created = service.create(command());

        assertThat(created.getPassword()).isEqualTo("hashed");
        assertThat(created.getCustomerId()).isEqualTo("jlema");
        ArgumentCaptor<CustomerEvent> event = ArgumentCaptor.forClass(CustomerEvent.class);
        verify(eventPublisher).publish(event.capture());
        assertThat(event.getValue().type()).isEqualTo(CustomerEventType.CUSTOMER_CREATED);
        assertThat(event.getValue().name()).isEqualTo("Jose Lema");
    }

    @Test
    void createFailsWhenCustomerIdExists() {
        when(repository.existsByCustomerId("jlema")).thenReturn(true);

        assertThatThrownBy(() -> service.create(command())).isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
        verify(eventPublisher, never()).publish(any());
    }

    @Test
    void patchOnlyChangesProvidedFields() {
        Customer existing = Customer.restore(1L, "jlema", "Jose Lema", Gender.MALE, 30, "1712345678",
                "Otavalo", "098254785", "hash", true);
        when(repository.findByCustomerId("jlema")).thenReturn(Optional.of(existing));
        when(repository.save(any(Customer.class))).thenAnswer(inv -> inv.getArgument(0));

        Customer patched = service.patch("jlema",
                new PatchCustomerCommand(null, null, null, null, "Nueva direccion", null, null, false));

        assertThat(patched.getAddress()).isEqualTo("Nueva direccion");
        assertThat(patched.getName()).isEqualTo("Jose Lema");
        assertThat(patched.isActive()).isFalse();
    }

    @Test
    void deleteFailsWhenCustomerDoesNotExist() {
        when(repository.findByCustomerId("x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete("x"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("x");
    }
}
