package ua.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Comment model with Jackson serialization support
 */
public class Comment {

    @JsonProperty("post_id")
    private String postId;

    @JsonProperty("user")
    private User user;

    @JsonProperty("content")
    private String content;

    @JsonProperty("comment_date")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate commentDate;

    // Default constructor for Jackson
    public Comment() {
    }

    @JsonCreator
    public Comment(@JsonProperty("post_id") String postId,
                   @JsonProperty("user") User user,
                   @JsonProperty("content") String content,
                   @JsonProperty("comment_date") LocalDate commentDate) {
        this.postId = Objects.requireNonNull(postId, "Post ID cannot be null");
        this.user = Objects.requireNonNull(user, "User cannot be null");
        this.content = Objects.requireNonNull(content, "Content cannot be null");
        this.commentDate = commentDate != null ? commentDate : LocalDate.now();
    }

    // Getters and setters
    public String getPostId() { return postId; }
    public void setPostId(String postId) { this.postId = postId; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public LocalDate getCommentDate() { return commentDate; }
    public void setCommentDate(LocalDate commentDate) { this.commentDate = commentDate; }

    // Methods for record-style access (for backward compatibility)
    public String postId() { return postId; }
    public User user() { return user; }
    public String content() { return content; }
    public LocalDate commentDate() { return commentDate; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Comment comment = (Comment) obj;
        return Objects.equals(postId, comment.postId) &&
                Objects.equals(user, comment.user) &&
                Objects.equals(content, comment.content) &&
                Objects.equals(commentDate, comment.commentDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(postId, user, content, commentDate);
    }

    @Override
    public String toString() {
        return String.format("Comment{postId='%s', user=%s, content='%s', commentDate=%s}",
                postId, user, content, commentDate);
    }
}