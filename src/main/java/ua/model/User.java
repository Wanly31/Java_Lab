package ua.model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.Comparator;

public record User(
        String username,
        String email,
        LocalDate registrationDate
) {
    private static final Logger logger = LoggerFactory.getLogger(User.class);

    // Ініціалізація record, валідація
    public User {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email");
        }
        logger.info("Created User: {}", this);
    }

    // Comparator за username (alphabetical)
    public static final Comparator<User> USERNAME_COMPARATOR =
            Comparator.comparing(User::username);

    // Comparator за email (alphabetical)
    public static final Comparator<User> EMAIL_COMPARATOR =
            Comparator.comparing(User::email);

    // Comparator за registrationDate (oldest first)
    public static final Comparator<User> REGISTRATION_DATE_COMPARATOR =
            Comparator.comparing(User::registrationDate);

    // Comparator за registrationDate descending (newest first)
    public static final Comparator<User> REGISTRATION_DATE_DESC_COMPARATOR =
            Comparator.comparing(User::registrationDate).reversed();
}
