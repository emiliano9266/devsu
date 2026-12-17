package com.devsu.account.application.port.in;


import java.math.BigDecimal;

public record RegisterMovementCommand(String accountNumber, BigDecimal amount) {
}
