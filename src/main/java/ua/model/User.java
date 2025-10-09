package ua.model;

import java.time.LocalDate;

public record User(
        String username,
        String email,
        LocalDate registrationDate
) {
    public User {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email");
        }
    }
}
