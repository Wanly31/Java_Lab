package ua.model;

import ua.util.PostUtils;

import java.time.LocalDate;

public class Post {
    private User user;
    private String content;
    private LocalDate postDate;

    public Post(User user, String content, String postDate) {
        if(user==null || content==null){
            throw new IllegalArgumentException("User and content cannot be null");
        }

        this.user = user;
        this.content = content;
        this.postDate = LocalDate.parse(postDate);
    }
    public User getUser() {
        return user;
    }

    public void setUser(User user){
        if(user==null){
            throw new IllegalArgumentException("User cannot be null");
        }
        this.user = user;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        if(content==null){
            throw new IllegalArgumentException("Content cannot be null");
        }
        this.content = content;
    }

    public LocalDate getPostDate() {
            return postDate;
    }

    public void setPostDate(LocalDate postDate) {
        this.postDate = postDate;
    }

    @Override
    public String toString() {
        return "Post{" + "user=" + user + ", content=" + content + ", postDate=" + postDate + '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Post post)) return false;
        return user.equals(post.user) && postDate.equals(post.postDate);
    }

    @Override
    public int hashCode() {
        return user.hashCode() + postDate.hashCode();
    }

}