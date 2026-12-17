package com.devsu.person.application.port.out;

import com.devsu.person.domain.event.CustomerEvent;

public interface CustomerEventPublisherPort {
    void publish(CustomerEvent event);
}
