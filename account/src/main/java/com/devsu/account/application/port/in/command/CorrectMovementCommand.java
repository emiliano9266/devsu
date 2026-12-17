package com.devsu.account.application.port.in;


import java.math.BigDecimal;

public record CorrectMovementCommand(BigDecimal amount) {
}
