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
 * Post model with Jackson serialization support and comprehensive validation
 */
public class Post {
    private static final Logger logger = LoggerFactory.getLogger(Post.class);

    @JsonProperty("author")
    private User author;

    @JsonProperty("content")
    private String content;

    @JsonProperty("date")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    // Default constructor for Jackson
    public Post() {
    }

    @JsonCreator
    public Post(@JsonProperty("author") User author,
                @JsonProperty("content") String content,
                @JsonProperty("date") LocalDate date) throws InvalidDataException {
        logger.info("Attempting to create Post with author: '{}', content length: {}",
                author != null ? author.getName() : "null",
                content != null ? content.length() : 0);

        List<String> errors = new ArrayList<>();
        ValidationUtils.validateUser(author, errors, "author");
        ValidationUtils.validateContent(content, errors, "content");
        ValidationUtils.validateDate(date, errors, "date");

        ValidationUtils.validateAndThrow(errors, "Post creation");

        this.author = author;
        this.content = content;
        this.date = date != null ? date : LocalDate.now();

        logger.info("Successfully created Post: {}", this);
    }

    // Getters and setters with validation
    public User getAuthor() {
        return author;
    }

    public void setAuthor(User author) throws InvalidDataException {
        logger.debug("Attempting to update author to '{}'", author != null ? author.getName() : "null");

        List<String> errors = new ArrayList<>();
        ValidationUtils.validateUser(author, errors, "author");
        ValidationUtils.validateAndThrow(errors, "Post author update");

        User oldAuthor = this.author;
        this.author = author;
        logger.info("Successfully updated Post author from '{}' to '{}'",
                oldAuthor != null ? oldAuthor.getName() : "null",
                author.getName());
    }

    // Compatibility getter
    public User getUser() {
        return author;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) throws InvalidDataException {
        logger.debug("Attempting to update content, new length: {}", content != null ? content.length() : 0);

        List<String> errors = new ArrayList<>();
        ValidationUtils.validateContent(content, errors, "content");
        ValidationUtils.validateAndThrow(errors, "Post content update");

        this.content = content;
        logger.info("Successfully updated Post content, new length: {}", content.length());
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) throws InvalidDataException {
        logger.debug("Attempting to update date to '{}'", date);

        List<String> errors = new ArrayList<>();
        ValidationUtils.validateDate(date, errors, "date");
        ValidationUtils.validateAndThrow(errors, "Post date update");

        LocalDate oldDate = this.date;
        this.date = date;
        logger.info("Successfully updated Post date from '{}' to '{}'", oldDate, date);
    }

    // Compatibility getter
    public LocalDate getPostDate() {
        return date;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Post post = (Post) obj;
        return Objects.equals(author, post.author) &&
                Objects.equals(content, post.content) &&
                Objects.equals(date, post.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(author, content, date);
    }

    @Override
    public String toString() {
        return String.format("Post{author=%s, content='%s', date=%s}",
                author, content != null && content.length() > 50 ? content.substring(0, 50) + "..." : content, date);
    }
}