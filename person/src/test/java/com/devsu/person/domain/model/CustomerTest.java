package com.devsu.person.domain.model;

import com.devsu.person.domain.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CustomerTest {

    private Customer newCustomer(Integer age) {
        return Customer.create("jlema", "Jose Lema", Gender.MALE, age, "1712345678",
                "Otavalo sn y principal", "098254785", "hash-1234", null);
    }

    @Test
    void createsActiveCustomerByDefault() {
        Customer customer = newCustomer(35);

        assertThat(customer.getCustomerId()).isEqualTo("jlema");
        assertThat(customer.getName()).isEqualTo("Jose Lema");
        assertThat(customer.getAge()).isEqualTo(35);
        assertThat(customer.getPassword()).isEqualTo("hash-1234");
        assertThat(customer.isActive()).isTrue();
    }

    @Test
    void rejectsAgeOutOfRange() {
        assertThatThrownBy(() -> newCustomer(Person.MIN_AGE - 1))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("La edad debe estar entre 18 y 110");
        assertThatThrownBy(() -> newCustomer(Person.MAX_AGE + 1))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void rejectsMissingRequiredData() {
        assertThatThrownBy(() -> Customer.create("jlema", " ", Gender.MALE, 35, "1712345678",
                "Otavalo", "098254785", "hash", true))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("name");
    }

    @Test
    void changesStatusAndPassword() {
        Customer customer = newCustomer(35);

        customer.changeStatus(false);
        customer.changePassword("new-hash");

        assertThat(customer.isActive()).isFalse();
        assertThat(customer.getPassword()).isEqualTo("new-hash");
    }
}
