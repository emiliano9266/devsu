package com.devsu.person.infrastructure.adapter.in.web;

import com.devsu.person.application.port.out.CustomerEventPublisherPort;
import com.devsu.person.domain.event.CustomerEvent;
import com.devsu.person.domain.event.CustomerEventType;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.endsWith;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CustomerControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerEventPublisherPort eventPublisher;

    private static final String CUSTOMER = """
            {
              "customerId": "mmontalvo",
              "name": "Marianela Montalvo",
              "gender": "female",
              "age": 28,
              "identification": "0102030405",
              "address": "Amazonas y NNUU",
              "phone": "097548965",
              "password": "5678",
              "status": true
            }
            """;

    @Test
    void fullCustomerLifecycle() throws Exception {
        mockMvc.perform(post("/api/clientes").contentType(MediaType.APPLICATION_JSON).content(CUSTOMER))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/clientes/mmontalvo")))
                .andExpect(jsonPath("$.name").value("Marianela Montalvo"))
                .andExpect(jsonPath("$.gender").value("FEMALE"))
                .andExpect(jsonPath("$.password").doesNotExist());

        mockMvc.perform(post("/api/clientes").contentType(MediaType.APPLICATION_JSON).content(CUSTOMER))
                .andExpect(status().isConflict());

        mockMvc.perform(patch("/api/clientes/mmontalvo").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"phone\":\"099999999\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone").value("099999999"));

        mockMvc.perform(get("/api/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(delete("/api/clientes/mmontalvo")).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/clientes/mmontalvo")).andExpect(status().isNotFound());

        ArgumentCaptor<CustomerEvent> events = ArgumentCaptor.forClass(CustomerEvent.class);
        verify(eventPublisher, times(3)).publish(events.capture());
        assertThat(events.getAllValues()).extracting(CustomerEvent::type)
                .containsExactly(CustomerEventType.CUSTOMER_CREATED, CustomerEventType.CUSTOMER_UPDATED,
                        CustomerEventType.CUSTOMER_DELETED);
    }

    @Test
    void validatesInput() throws Exception {
        mockMvc.perform(post("/api/clientes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"age\":-5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Datos inválidos"))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.age").exists());
    }
}
