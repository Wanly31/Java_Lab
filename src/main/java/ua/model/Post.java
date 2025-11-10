package ua.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Post model with Jackson serialization support
 */
public class Post {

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
                @JsonProperty("date") LocalDate date) {
        this.author = Objects.requireNonNull(author, "Author cannot be null");
        setContent(content);
        this.date = date != null ? date : LocalDate.now();
    }

    // Getters and setters
    public User getAuthor() { return author; }
    public void setAuthor(User author) {
        this.author = Objects.requireNonNull(author, "Author cannot be null");
    }

    // Додатковий getter для сумісності
    public User getUser() { return author; }

    public String getContent() { return content; }
    public void setContent(String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Content cannot be null or empty");
        }
        this.content = content;
    }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    // Додатковий getter для сумісності
    public LocalDate getPostDate() { return date; }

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
                author, content, date);
    }
}