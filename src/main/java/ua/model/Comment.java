package ua.model;

import ua.util.CommentUtils;
import java.time.LocalDate;

public record Comment(
        String post,
        User user,
        String comment,
        LocalDate commentDate
) {
    public Comment {
        if (post == null || user == null) {
            throw new IllegalArgumentException("Post or User is null");
        }
        if (comment == null || comment.length() < 3 || comment.length() > 300) {
            throw new IllegalArgumentException("Comment must be 3..300 chars");
        }
        if (commentDate != null && !CommentUtils.isRecent(commentDate)) {
            System.out.println("⚠️ Comment is older than 7 days");
        }
    }

    public static Comment create(String post, User user, String comment) {
        return new Comment(post, user, comment, LocalDate.now());
    }
}
