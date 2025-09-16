package ua.util;

public class UserUtils {

    private UserUtils() {}

    public static String formatName(String username) {
        if (username == null || username.isBlank()) return "";
        return username.trim();
    }

    public static String formatEmail(String email) {
        if (email == null || email.isBlank()) return "";
        return email.toLowerCase().trim();
    }

    public static String generateEmailFromNames(String... names) {
        if (names == null || names.length == 0) return null;

        for (String name : names) {
            if (name == null || name.isBlank()) return null;
        }

        StringBuilder emailBuilder = new StringBuilder();
        for (int i = 0; i < names.length; i++) {
            if (i > 0) emailBuilder.append(".");
            emailBuilder.append(names[i].toLowerCase().trim());
        }

        emailBuilder.append("@university.edu");
        return emailBuilder.toString();
    }

    public static boolean isValidName(String username) {
        return ValidationHelper.isStringLengthBetween(username, 1, 20);
    }

    public static boolean isValidEmail(String email){
        return ValidationHelper.isStringMatchPattern(email, "^[\\w.-]+@[\\w-]+(\\.[\\w-]+)*\\.[a-zA-Z]{2,}$");
    }
}
