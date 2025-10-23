package ua.util;

import ua.exceptions.InvalidDataException;

import java.util.logging.Logger;

public class UserUtils {

    private static final Logger logger = Logger.getLogger(UserUtils.class.getName());

    private UserUtils() {}

    public static String formatName(String username) throws InvalidDataException {
        if (username == null || username.isBlank()) {
            logger.warning("Invalid username: null or blank");
            throw new InvalidDataException("Username cannot be empty");
        }
        String formatted = username.trim();
        logger.info("Formatted username: " + formatted);
        return formatted;
    }

    public static String formatEmail(String email) throws InvalidDataException {
        if (email == null || email.isBlank()) {
            logger.warning("Invalid email: null or blank");
            throw new InvalidDataException("Email cannot be empty");
        }
        String formatted = email.toLowerCase().trim();
        if (!isValidEmail(formatted)) {
            logger.warning("Invalid email format: " + email);
            throw new InvalidDataException("Invalid email format: " + email);
        }
        logger.info("Formatted email: " + formatted);
        return formatted;
    }

    public static String generateEmailFromNames(String... names) throws InvalidDataException {
        if (names == null || names.length == 0) {
            logger.warning("generateEmailFromNames called with empty array");
            throw new InvalidDataException("Names cannot be empty");
        }

        for (String name : names) {
            if (name == null || name.isBlank()) {
                logger.warning("Invalid name detected while generating email");
                throw new InvalidDataException("Each name must be non-empty");
            }
        }

        StringBuilder emailBuilder = new StringBuilder();
        for (int i = 0; i < names.length; i++) {
            if (i > 0) emailBuilder.append(".");
            emailBuilder.append(names[i].toLowerCase().trim());
        }

        emailBuilder.append("@university.edu");
        String email = emailBuilder.toString();
        logger.info("Generated email: " + email);
        return email;
    }

    public static boolean isValidName(String username) {
        return ValidationHelper.isStringLengthBetween(username, 1, 20);
    }

    public static boolean isValidEmail(String email){
        return ValidationHelper.isStringMatchPattern(
                email,
                "^[\\w.-]+@[\\w-]+(\\.[\\w-]+)*\\.[a-zA-Z]{2,}$"
        );
    }
}
