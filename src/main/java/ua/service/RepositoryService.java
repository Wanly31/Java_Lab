package ua.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.model.*;
import ua.repository.*;
import ua.exceptions.InvalidDataException;

import java.util. ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Service layer for repository operations with file caching
 */
public class RepositoryService {
    private static final Logger logger = LoggerFactory. getLogger(RepositoryService. class);
    private static RepositoryService instance;

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final CacheService cacheService;

    private RepositoryService() {
        this.userRepository = new UserRepository();
        this.postRepository = new PostRepository();
        this.commentRepository = new CommentRepository();
        this.cacheService = CacheService.getInstance();
    }

    public static synchronized RepositoryService getInstance() {
        if (instance == null) {
            instance = new RepositoryService();
        }
        return instance;
    }

    public void loadAllDataFromFiles() {
        logger.info("▶ Loading all data from files in parallel...");

        CompletableFuture<Void> loadUsers = CompletableFuture. runAsync(() -> {
            logger.info("[THREAD: {}] Loading users.. .", Thread.currentThread().getName());
            List<User> users = cacheService.loadFromFile("users", User.class);
            users.forEach(userRepository::add);
            logger.info("✓ Loaded {} users", users.size());
        });

        CompletableFuture<Void> loadPosts = CompletableFuture.runAsync(() -> {
            logger.info("[THREAD: {}] Loading posts...", Thread. currentThread().getName());
            List<Post> posts = cacheService.loadFromFile("posts", Post.class);
            posts.forEach(postRepository::add);
            logger.info("✓ Loaded {} posts", posts.size());
        });

        CompletableFuture<Void> loadComments = CompletableFuture.runAsync(() -> {
            logger.info("[THREAD: {}] Loading comments...", Thread. currentThread().getName());
            List<Comment> comments = cacheService.loadFromFile("comments", Comment.class);
            comments.forEach(commentRepository::add);
            logger.info("✓ Loaded {} comments", comments.size());
        });

        // Wait for all to complete
        CompletableFuture.allOf(loadUsers, loadPosts, loadComments)
                .thenRun(() -> logger.info("✓ All data loaded successfully"))
                .exceptionally(ex -> {
                    logger.error("✗ Error loading data: {}", ex.getMessage(), ex);
                    return null;
                })
                .join();
    }

    /**
     * Save all data to files
     */
    public void saveAllDataToFiles() {
        logger.info("▶ Saving all data to files...");
        cacheService.saveToFile("users", userRepository.getAll());
        cacheService.saveToFile("posts", postRepository.getAll());
        cacheService.saveToFile("comments", commentRepository. getAll());
        logger.info("✓ All data saved successfully");
    }

    // ==================== USER OPERATIONS ====================

    public List<User> getAllUsers() {
        return userRepository.getAll();
    }

    public Optional<User> getUserByName(String name) {
        return userRepository.findByIdentity(name);
    }

    public User createUser(User user) {
        userRepository.add(user);
        cacheService.saveToFile("users", userRepository. getAll());
        logger.info("Created user: {}", user.getName());
        return user;
    }

    public Optional<User> updateUser(String name, User updatedUser) {
        Optional<User> existing = userRepository.findByIdentity(name);
        if (existing.isPresent()) {
            userRepository.remove(existing.get());
            userRepository.add(updatedUser);
            cacheService.saveToFile("users", userRepository.getAll());
            logger.info("Updated user: {}", name);
            return Optional.of(updatedUser);
        }
        return Optional.empty();
    }

    public boolean deleteUser(String name) {
        Optional<User> user = userRepository. findByIdentity(name);
        if (user.isPresent()) {
            userRepository.remove(user.get());
            cacheService.saveToFile("users", userRepository.getAll());
            logger.info("Deleted user: {}", name);
            return true;
        }
        return false;
    }

    // ==================== POST OPERATIONS ====================

    public List<Post> getAllPosts() {
        return postRepository.getAll();
    }

    public List<Post> getPostsByUser(User user) {
        return postRepository.findByUser(user);
    }

    public Post createPost(Post post) {
        postRepository.add(post);
        cacheService.saveToFile("posts", postRepository.getAll());
        logger.info("Created post by: {}", post.getAuthor().getName());
        return post;
    }

    public boolean deletePost(Post post) {
        boolean removed = postRepository.remove(post);
        if (removed) {
            cacheService.saveToFile("posts", postRepository.getAll());
            logger.info("Deleted post");
        }
        return removed;
    }

    // ==================== COMMENT OPERATIONS ====================

    public List<Comment> getAllComments() {
        return commentRepository.getAll();
    }

    public List<Comment> getCommentsByPostId(String postId) {
        return commentRepository.findByPostId(postId);
    }

    public Comment createComment(Comment comment) {
        commentRepository.add(comment);
        cacheService.saveToFile("comments", commentRepository. getAll());
        logger.info("Created comment for post: {}", comment.getPostId());
        return comment;
    }

    public boolean deleteComment(Comment comment) {
        boolean removed = commentRepository.remove(comment);
        if (removed) {
            cacheService.saveToFile("comments", commentRepository.getAll());
            logger.info("Deleted comment");
        }
        return removed;
    }

    // ==================== GETTERS ====================

    public UserRepository getUserRepository() {
        return userRepository;
    }

    public PostRepository getPostRepository() {
        return postRepository;
    }

    public CommentRepository getCommentRepository() {
        return commentRepository;
    }
}