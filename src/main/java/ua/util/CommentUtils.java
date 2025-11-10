package ua.util;

import ua.model.Comment;
import java.time.LocalDate;

public class CommentUtils {

    public static boolean isRecent(LocalDate commentDate) {
        return commentDate != null && !commentDate.isBefore(LocalDate.now().minusDays(7));
    }

    public static String format(Comment comment) {
        if (comment == null) return "null";
        return String.format("[%s] %s: %s",
                comment.commentDate(),
                comment.user().getName(),  // Використовуємо getName() замість username()
                comment.content());
    }
}