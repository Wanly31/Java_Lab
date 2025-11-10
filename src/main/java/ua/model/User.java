package ua.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.time.LocalDate;
import java.util.Objects;

/**
 * User model with Jackson serialization support
 */
public class User {

    @JsonProperty("name")
    private String name;

    @JsonProperty("email")
    private String email;

    @JsonProperty("registration_date")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate registrationDate;

    // Default constructor for Jackson
    public User() {
    }

    @JsonCreator
    public User(@JsonProperty("name") String name,
                @JsonProperty("email") String email,
                @JsonProperty("registration_date") LocalDate registrationDate) {
        validateName(name);
        validateEmail(email);
        this.name = name;
        this.email = email;
        this.registrationDate = registrationDate != null ? registrationDate : LocalDate.now();
    }

    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or empty");
        }
    }

    private void validateEmail(String email) {
        if (email == null || email.trim().isEmpty() || !email.contains("@")) {
            throw new IllegalArgumentException("Email must be valid");
        }
    }

    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) {
        validateName(name);
        this.name = name;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        validateEmail(email);
        this.email = email;
    }

    public LocalDate getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        User user = (User) obj;
        return Objects.equals(name, user.name) &&
                Objects.equals(email, user.email) &&
                Objects.equals(registrationDate, user.registrationDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, email, registrationDate);
    }

    @Override
    public String toString() {
        return String.format("User{name='%s', email='%s', registrationDate=%s}",
                name, email, registrationDate);
    }
}