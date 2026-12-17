package com.devsu.account.infrastructure.adapter.in.web;

import com.devsu.account.infrastructure.adapter.in.messaging.CustomerEventListener;
import com.devsu.account.infrastructure.adapter.in.messaging.CustomerEventMessage;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MovementIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerEventListener listener;

    @BeforeEach
    void customerSynchronizedThroughEvent() {
        listener.onCustomerEvent(new CustomerEventMessage("CUSTOMER_CREATED", "mmontalvo",
                "Marianela Montalvo", true));
    }

    private void openAccount(String number, String type, String balance, String customerId) throws Exception {
        mockMvc.perform(post("/api/cuentas").contentType(MediaType.APPLICATION_JSON).content("""
                        {"accountNumber":"%s","accountType":"%s","initialBalance":%s,"status":true,"customerId":"%s"}
                        """.formatted(number, type, balance, customerId)))
                .andExpect(status().isCreated());
    }

    private ResultActions movement(String number, String amount) throws Exception {
        return mockMvc.perform(post("/api/movimientos").contentType(MediaType.APPLICATION_JSON).content("""
                {"accountNumber":"%s","amount":%s}
                """.formatted(number, amount)));
    }

    @Test
    void movementsAndAccountStatementFlow() throws Exception {
        openAccount("225487", "CHECKING", "100", "mmontalvo");
        openAccount("496825", "SAVINGS", "540", "mmontalvo");

        movement("225487", "600")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.balance").value(700))
                .andExpect(jsonPath("$.previousBalance").value(100));

        movement("496825", "-540")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.movementType").value("WITHDRAWAL"))
                .andExpect(jsonPath("$.amount").value(-540))
                .andExpect(jsonPath("$.balance").value(0));

        movement("496825", "-1")
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value("Saldo no disponible"));

        mockMvc.perform(get("/api/cuentas/496825"))
                .andExpect(jsonPath("$.availableBalance").value(0));

        String today = LocalDate.now().toString();
        mockMvc.perform(get("/api/reportes").param("fecha", today + "," + today).param("cliente", "mmontalvo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customer.name").value("Marianela Montalvo"))
                .andExpect(jsonPath("$.accounts.length()").value(2))
                .andExpect(jsonPath("$.accounts[0].accountNumber").value("225487"))
                .andExpect(jsonPath("$.accounts[0].availableBalance").value(700))
                .andExpect(jsonPath("$.details.length()").value(2))
                .andExpect(jsonPath("$.details[0].accountNumber").value("225487"))
                .andExpect(jsonPath("$.details[0].initialBalance").value(100))
                .andExpect(jsonPath("$.details[0].movement").value(600))
                .andExpect(jsonPath("$.details[0].availableBalance").value(700));
    }

    @Test
    void onlyLastMovementCanBeCorrected() throws Exception {
        listener.onCustomerEvent(new CustomerEventMessage("CUSTOMER_CREATED", "jlema", "Jose Lema", true));
        openAccount("585545", "CHECKING", "1000", "jlema");
        String first = movement("585545", "100").andReturn().getResponse().getContentAsString();
        movement("585545", "-50").andExpect(status().isCreated());
        long firstId = JsonPath.parse(first).read("$.id", Long.class);

        mockMvc.perform(put("/api/movimientos/" + firstId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":200}"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void concurrentWithdrawalsNeverOverdrawTheAccount() throws Exception {
        openAccount("478758", "SAVINGS", "100", "mmontalvo");
        int threads = 10;
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        List<Future<Integer>> results = new ArrayList<>();
        try {
            for (int i = 0; i < threads; i++) {
                Callable<Integer> withdrawal = () -> {
                    start.await();
                    return movement("478758", "-20").andReturn().getResponse().getStatus();
                };
                results.add(executor.submit(withdrawal));
            }
            start.countDown();
            List<Integer> statuses = new ArrayList<>();
            for (Future<Integer> result : results) {
                statuses.add(result.get());
            }
            assertThat(statuses).filteredOn(status -> status == 201).hasSize(5);
            assertThat(statuses).filteredOn(status -> status == 422).hasSize(5);
        } finally {
            executor.shutdownNow();
        }

        mockMvc.perform(get("/api/cuentas/478758"))
                .andExpect(jsonPath("$.availableBalance").value(0));
        mockMvc.perform(get("/api/movimientos").param("accountNumber", "478758"))
                .andExpect(jsonPath("$.content.length()").value(5));
    }

    @Test
    void rejectsUnknownCustomerAndInvalidRange() throws Exception {
        mockMvc.perform(post("/api/cuentas").contentType(MediaType.APPLICATION_JSON).content("""
                        {"accountNumber":"111111","accountType":"SAVINGS","initialBalance":10,"customerId":"nobody"}
                        """))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/reportes").param("fecha", "2022-02-10,2022-02-01").param("cliente", "mmontalvo"))
                .andExpect(status().isBadRequest());
    }
}
