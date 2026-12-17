package com.devsu.person.application.port.out;

public interface PasswordHasherPort {
    String hash(String rawPassword);
}
