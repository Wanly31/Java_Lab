package ua.util;

import ua.exceptions.InvalidDataException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Utility class for common validation operations
 */
public class ValidationUtils {
    private static final Logger logger = LoggerFactory.getLogger(ValidationUtils.class);
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    public static void validateAndThrow(List<String> errors, String context) throws InvalidDataException {
        if (!errors.isEmpty()) {
            logger.warn("Validation failed for {}: {}", context, String.join("; ", errors));
            throw new InvalidDataException(errors);
        }
        logger.debug("Validation passed for {}", context);
    }

    public static void validateName(String name, List<String> errors) {
        if (name == null) {
            errors.add("name: cannot be null");
        } else if (name.trim().isEmpty()) {
            errors.add("name: cannot be empty");
        } else if (name.length() > 100) {
            errors.add("name: cannot be longer than 100 characters");
        }
    }

    public static void validateEmail(String email, List<String> errors) {
        if (email == null) {
            errors.add("email: cannot be null");
        } else if (email.trim().isEmpty()) {
            errors.add("email: cannot be empty");
        } else if (!EMAIL_PATTERN.matcher(email).matches()) {
            errors.add("email: must be a valid email address");
        } else if (email.length() > 255) {
            errors.add("email: cannot be longer than 255 characters");
        }
    }

    public static void validateContent(String content, List<String> errors, String fieldName) {
        if (content == null) {
            errors.add(fieldName + ": cannot be null");
        } else if (content.trim().isEmpty()) {
            errors.add(fieldName + ": cannot be empty");
        } else if (content.length() > 5000) {
            errors.add(fieldName + ": cannot be longer than 5000 characters");
        }
    }

    public static void validatePostId(String postId, List<String> errors) {
        if (postId == null) {
            errors.add("postId: cannot be null");
        } else if (postId.trim().isEmpty()) {
            errors.add("postId: cannot be empty");
        }
    }

    public static void validateUser(Object user, List<String> errors, String fieldName) {
        if (user == null) {
            errors.add(fieldName + ": cannot be null");
        }
    }

    public static void validateDate(LocalDate date, List<String> errors, String fieldName) {
        if (date != null && date.isAfter(LocalDate.now())) {
            errors.add(fieldName + ": cannot be in the future");
        }
    }
}