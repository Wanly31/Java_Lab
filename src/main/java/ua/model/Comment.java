package ua.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.exceptions.InvalidDataException;
import ua.util.ValidationUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Comment model with Jackson serialization support and comprehensive validation
 */
public class Comment {
    private static final Logger logger = LoggerFactory.getLogger(Comment.class);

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
                   @JsonProperty("comment_date") LocalDate commentDate) throws InvalidDataException {
        logger.info("Attempting to create Comment for post '{}' by user '{}'",
                postId, user != null ? user.getName() : "null");

        List<String> errors = new ArrayList<>();
        ValidationUtils.validatePostId(postId, errors);
        ValidationUtils.validateUser(user, errors, "user");
        ValidationUtils.validateContent(content, errors, "content");
        ValidationUtils.validateDate(commentDate, errors, "commentDate");

        ValidationUtils.validateAndThrow(errors, "Comment creation");

        this.postId = postId;
        this.user = user;
        this.content = content;
        this.commentDate = commentDate != null ? commentDate : LocalDate.now();

        logger.info("Successfully created Comment: {}", this);
    }

    // Getters and setters with validation
    public String getPostId() {
        return postId;
    }

    public void setPostId(String postId) throws InvalidDataException {
        logger.debug("Attempting to update postId to '{}'", postId);

        List<String> errors = new ArrayList<>();
        ValidationUtils.validatePostId(postId, errors);
        ValidationUtils.validateAndThrow(errors, "Comment postId update");

        String oldPostId = this.postId;
        this.postId = postId;
        logger.info("Successfully updated Comment postId from '{}' to '{}'", oldPostId, postId);
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) throws InvalidDataException {
        logger.debug("Attempting to update user to '{}'", user != null ? user.getName() : "null");

        List<String> errors = new ArrayList<>();
        ValidationUtils.validateUser(user, errors, "user");
        ValidationUtils.validateAndThrow(errors, "Comment user update");

        User oldUser = this.user;
        this.user = user;
        logger.info("Successfully updated Comment user from '{}' to '{}'",
                oldUser != null ? oldUser.getName() : "null",
                user.getName());
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) throws InvalidDataException {
        logger.debug("Attempting to update content, new length: {}", content != null ? content.length() : 0);

        List<String> errors = new ArrayList<>();
        ValidationUtils.validateContent(content, errors, "content");
        ValidationUtils.validateAndThrow(errors, "Comment content update");

        this.content = content;
        logger.info("Successfully updated Comment content, new length: {}", content.length());
    }

    public LocalDate getCommentDate() {
        return commentDate;
    }

    public void setCommentDate(LocalDate commentDate) throws InvalidDataException {
        logger.debug("Attempting to update comment date to '{}'", commentDate);

        List<String> errors = new ArrayList<>();
        ValidationUtils.validateDate(commentDate, errors, "commentDate");
        ValidationUtils.validateAndThrow(errors, "Comment date update");

        LocalDate oldDate = this.commentDate;
        this.commentDate = commentDate;
        logger.info("Successfully updated Comment date from '{}' to '{}'", oldDate, commentDate);
    }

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
                postId, user,
                content != null && content.length() > 50 ? content.substring(0, 50) + "..." : content,
                commentDate);
    }
}