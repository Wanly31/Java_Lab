package ua.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.exceptions.InvalidDataException;
import ua.util.ValidationUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * User model with Jackson serialization support and comprehensive validation
 */
public class User {
    private static final Logger logger = LoggerFactory.getLogger(User.class);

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
                @JsonProperty("registration_date") LocalDate registrationDate) throws InvalidDataException {
        logger.info("Attempting to create User with name: '{}', email: '{}'", name, email);

        List<String> errors = new ArrayList<>();
        ValidationUtils.validateName(name, errors);
        ValidationUtils.validateEmail(email, errors);
        ValidationUtils.validateDate(registrationDate, errors, "registrationDate");

        ValidationUtils.validateAndThrow(errors, "User creation");

        this.name = name;
        this.email = email;
        this.registrationDate = registrationDate != null ? registrationDate : LocalDate.now();

        logger.info("Successfully created User: {}", this);
    }

    // Getters and setters with validation
    public String getName() {
        return name;
    }

    public void setName(String name) throws InvalidDataException {
        logger.debug("Attempting to update name from '{}' to '{}'", this.name, name);

        List<String> errors = new ArrayList<>();
        ValidationUtils.validateName(name, errors);
        ValidationUtils.validateAndThrow(errors, "User name update");

        String oldName = this.name;
        this.name = name;
        logger.info("Successfully updated User name from '{}' to '{}'", oldName, name);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) throws InvalidDataException {
        logger.debug("Attempting to update email from '{}' to '{}'", this.email, email);

        List<String> errors = new ArrayList<>();
        ValidationUtils.validateEmail(email, errors);
        ValidationUtils.validateAndThrow(errors, "User email update");

        String oldEmail = this.email;
        this.email = email;
        logger.info("Successfully updated User email from '{}' to '{}'", oldEmail, email);
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(LocalDate registrationDate) throws InvalidDataException {
        logger.debug("Attempting to update registration date to '{}'", registrationDate);

        List<String> errors = new ArrayList<>();
        ValidationUtils.validateDate(registrationDate, errors, "registrationDate");
        ValidationUtils.validateAndThrow(errors, "User registration date update");

        LocalDate oldDate = this.registrationDate;
        this.registrationDate = registrationDate;
        logger.info("Successfully updated User registration date from '{}' to '{}'", oldDate, registrationDate);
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