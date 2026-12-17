package com.devsu.account.application.port.in;

public interface SyncCustomerUseCase {
    void upsert(String customerId, String name, boolean status);

    void delete(String customerId);
}
