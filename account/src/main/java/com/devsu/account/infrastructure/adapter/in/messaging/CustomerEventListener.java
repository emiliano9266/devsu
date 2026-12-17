package com.devsu.account.infrastructure.adapter.in.messaging;

import com.devsu.account.application.port.in.SyncCustomerUseCase;
import io.awspring.cloud.sqs.annotation.SqsListener;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerEventListener {

    private final SyncCustomerUseCase syncCustomerUseCase;

    @SqsListener("${app.messaging.queue}")
    public void onCustomerEvent(CustomerEventMessage event) {
        log.info("Event received: {} for customer {}", event.type(), event.customerId());
        if (event.customerId() == null || event.type() == null) {
            log.warn("Invalid event ignored: {}", event);
            return;
        }
        switch (event.type()) {
            case "CUSTOMER_CREATED", "CUSTOMER_UPDATED" -> syncCustomerUseCase.upsert(event.customerId(),
                    event.name(), event.status());
            case "CUSTOMER_DELETED" -> syncCustomerUseCase.delete(event.customerId());
            default -> log.warn("Unknown event type ignored: {}", event.type());
        }
    }
}
