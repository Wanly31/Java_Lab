package ua.model;

import ua.util.UserUtils;

import java.time.LocalDate;

public class User {
    private String username;
    private String email;
    private LocalDate registrationDate;

    // Конструктор
    public User(String username, String email, LocalDate registrationDate) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email");
        }
        this.username = username;
        this.email = email;
        this.registrationDate = registrationDate;
    }

    // Геттери та сеттери
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email");
        }
        this.email = email;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }

    // toString, equals, hashCode
    @Override
    public String toString() {
        return "User{" +
                "username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", registrationDate=" + registrationDate +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof User user)) return false;
        return username.equals(user.username) && email.equals(user.email);
    }

    @Override
    public int hashCode() {
        return username.hashCode() + email.hashCode();
    }


}
