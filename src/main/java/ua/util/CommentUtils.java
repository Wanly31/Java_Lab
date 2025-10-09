package ua.util;
import ua.model.Comment;

import java.time.LocalDate;

public class CommentUtils {
    private CommentUtils(){}

    public static boolean isRecent(LocalDate date) {
        return date != null && date.isAfter(LocalDate.now().minusDays(7));
    }

    public static String format(Comment comment) {
        return String.format("[%s] %s: %s",
                comment.commentDate(),
                comment.user().username(),
                comment.comment());
    }
}
