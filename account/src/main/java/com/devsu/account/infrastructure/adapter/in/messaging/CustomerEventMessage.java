package com.devsu.account.infrastructure.adapter.in.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CustomerEventMessage(
        String type,
        String customerId,
        String name,
        boolean status) {
}
