package ua.util;

public class PostUtils {

    private  PostUtils() {}

    public static String formatName(String username) {
        if (username == null || username.isBlank()) return "";
        return username.trim();
    }
    private static boolean isValidContent(String content){
        return ValidationHelper.isStringLengthBetween(content, 0, 150);
    }

}