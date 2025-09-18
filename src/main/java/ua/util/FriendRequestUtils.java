package ua.util;

import ua.model.FriendRequest;
import ua.model.User;

import java.time.LocalDate;

public class FriendRequestUtils {
    private FriendRequestUtils(){}

    // перевірка чи запит актуальний (наприклад, не старше 30 днів)
    public static boolean isActive(FriendRequest request) {
        return request.getSendDate().isAfter(LocalDate.now().minusDays(30));
    }
    // перевірка чи це не сам собі надсилає
    public static boolean isNotSelfRequest(User sender, User receiver) {
        return sender != null && receiver != null && !sender.equals(receiver);
    }

    public static String format(FriendRequest request) {
        return String.format("From: %s To: %s On: %s Content: %s",
                request.getSender(),
                request.getReceiver(),
                request.getSendDate(),
                request.getContent());
    }
}
