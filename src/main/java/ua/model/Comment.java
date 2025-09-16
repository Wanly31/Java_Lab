package ua.model;

import ua.util.CommentUtils;

import java.time.LocalDate;

public class Comment{
    private String post;
    private ua.model.User user;
    private String comment;
    private LocalDate commentDate;

    public Comment(String post, User user, String comment,  LocalDate commentDate){
        if(post==null || user==null || comment==null){
        throw new IllegalArgumentException("Post or User is null");
        }
        this.post = post;
        this.user = user;
        this.comment = comment;
        this.commentDate = commentDate;
    }

    public String getPost() {
        return post;
    }
    public void setPost(String post) {
        if(post==null){
            throw new IllegalArgumentException("Post is null");
        }
        this.post = post;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        if(user==null){
            throw new IllegalArgumentException("User is null");
        }
        this.user = user;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        if(comment==null){
            throw new IllegalArgumentException("Comment is null");
        }
        this.comment = comment;
    }
    public LocalDate getCommentDate() {
        return commentDate;
    }
    public void setCommentDate(LocalDate commentDate) {
        this.commentDate = commentDate;
    }

    @Override
    public String toString() {
        return "Comment { Post="+ post + "user=" + user + ", content=" + comment + ", postDate=" + commentDate + '}';
    }
}