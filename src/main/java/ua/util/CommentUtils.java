package ua.util;
import ua.model.Comment;

import java.time.LocalDate;

public class CommentUtils {
    private CommentUtils(){}

    public static boolean isRecent(Comment comment) {
        LocalDate date = comment.getCommentDate();
        return date != null && date.isAfter(LocalDate.now().minusDays(7));
    }

    public static boolean isValidLength(Comment comment, int min, int max) {
        String content = comment.getComment();
        return content != null && content.length() >= min && content.length() <= max;
    }

    public static String format(Comment comment) {
        return String.format("[%s] %s: %s",
                comment.getCommentDate(),
                comment.getUser(),
                comment.getComment());
    }
}
