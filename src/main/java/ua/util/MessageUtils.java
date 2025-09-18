package ua.util;

import ua.model.User;

public class MessageUtils {
    private MessageUtils(){}

    // перевірка чи це не сам собі надсилає
    public static boolean isNotSelfMessage(User sender, User receiver) {
        return sender != null && receiver != null && !sender.equals(receiver);
    }
}
