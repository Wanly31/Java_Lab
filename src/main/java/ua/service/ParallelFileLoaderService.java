package ua.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.exceptions.InvalidDataException;
import ua.model.*;
import ua.repository.*;
import ua.util.PerformanceLogger;
import ua.util.ThreadSafeCollectionUtils;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Service for parallel loading of data from files using various approaches
 */
public class ParallelFileLoaderService {
    private static final Logger logger = LoggerFactory.getLogger(ParallelFileLoaderService.class);
    private final FileReaderService fileReaderService;
    private final PerformanceLogger performanceLogger;

    public ParallelFileLoaderService(FileReaderService fileReaderService, PerformanceLogger performanceLogger) {
        this.fileReaderService = fileReaderService;
        this.performanceLogger = performanceLogger;
        logger.info("Initialized ParallelFileLoaderService");
    }

    /**
     * Load all collections using CompletableFuture (Async approach)
     */
    public void loadAllDataAsyncApproach(
            UserRepository userRepo,
            PostRepository postRepo,
            CommentRepository commentRepo,
            MessageRepository messageRepo,
            FriendRequestRepository friendRequestRepo,
            String usersFile,
            String postsFile,
            String commentsFile,
            String messagesFile,
            String friendRequestsFile) {

        PerformanceLogger.PerformanceMetrics metrics = performanceLogger.startOperation(
                "Load All Data", "CompletableFuture");

        try {
            CompletableFuture<Void> loadUsers = CompletableFuture.supplyAsync(() -> {
                try {
                    logger.info("Starting async load of users from {}", usersFile);
                    List<User> users = fileReaderService.readUsersFromFile(usersFile);
                    performanceLogger.logProcessing("Users", users.size(), users.size());
                    return users;
                } catch (Exception e) {
                    logger.error("Error loading users: {}", e.getMessage(), e);
                    throw new RuntimeException(e);
                }
            }).thenAccept(users -> {
                logger.info("Adding {} users to repository", users.size());
                users.parallelStream().forEach(userRepo::add);
                metrics.itemsProcessed += users.size();
            });

            CompletableFuture<Void> loadPosts = CompletableFuture.supplyAsync(() -> {
                try {
                    logger.info("Starting async load of posts from {}", postsFile);
                    List<Post> posts = fileReaderService.readPostsFromJsonFile(postsFile);
                    performanceLogger.logProcessing("Posts", posts.size(), posts.size());
                    return posts;
                } catch (Exception e) {
                    logger.error("Error loading posts: {}", e.getMessage(), e);
                    throw new RuntimeException(e);
                }
            }).thenAccept(posts -> {
                logger.info("Adding {} posts to repository", posts.size());
                posts.parallelStream().forEach(postRepo::add);
                metrics.itemsProcessed += posts.size();
            });

            CompletableFuture<Void> loadComments = CompletableFuture.supplyAsync(() -> {
                try {
                    logger.info("Starting async load of comments from {}", commentsFile);
                    List<Comment> comments = fileReaderService.readCommentsFromJsonFile(commentsFile);
                    performanceLogger.logProcessing("Comments", comments.size(), comments.size());
                    return comments;
                } catch (Exception e) {
                    logger.error("Error loading comments: {}", e.getMessage(), e);
                    throw new RuntimeException(e);
                }
            }).thenAccept(comments -> {
                logger.info("Adding {} comments to repository", comments.size());
                comments.parallelStream().forEach(commentRepo::add);
                metrics.itemsProcessed += comments.size();
            });

            CompletableFuture<Void> loadMessages = CompletableFuture.supplyAsync(() -> {
                try {
                    logger.info("Starting async load of messages from {}", messagesFile);
                    List<Message> messages = fileReaderService.readMessagesFromFile(messagesFile);
                    performanceLogger.logProcessing("Messages", messages.size(), messages.size());
                    return messages;
                } catch (Exception e) {
                    logger.error("Error loading messages: {}", e.getMessage(), e);
                    throw new RuntimeException(e);
                }
            }).thenAccept(messages -> {
                logger.info("Adding {} messages to repository", messages.size());
                messages.parallelStream().forEach(messageRepo::add);
                metrics.itemsProcessed += messages.size();
            });

            CompletableFuture<Void> loadFriendRequests = CompletableFuture.supplyAsync(() -> {
                try {
                    logger.info("Starting async load of friend requests from {}", friendRequestsFile);
                    List<FriendRequest> requests = fileReaderService.readFriendRequestsFromFile(friendRequestsFile);
                    performanceLogger.logProcessing("FriendRequests", requests.size(), requests.size());
                    return requests;
                } catch (Exception e) {
                    logger.error("Error loading friend requests: {}", e.getMessage(), e);
                    throw new RuntimeException(e);
                }
            }).thenAccept(requests -> {
                logger.info("Adding {} friend requests to repository", requests.size());
                requests.parallelStream().forEach(friendRequestRepo::add);
                metrics.itemsProcessed += requests.size();
            });

            // Wait for all to complete
            CompletableFuture.allOf(loadUsers, loadPosts, loadComments, loadMessages, loadFriendRequests)
                    .handle((v, ex) -> {
                        if (ex != null) {
                            logger.error("Error during async loading: {}", ex.getMessage(), ex);
                            performanceLogger.recordError(metrics, (Exception) ex);
                        } else {
                            performanceLogger.endOperation(metrics);
                            logger.info("✓ Successfully loaded all data asynchronously");
                        }
                        return null;
                    })
                    .join();

        } catch (Exception e) {
            logger.error("Critical error in async loading: {}", e.getMessage(), e);
            performanceLogger.recordError(metrics, e);
        }
    }

    /**
     * Load all collections using parallelStream
     */
    public void loadAllDataParallelStreamApproach(
            UserRepository userRepo,
            PostRepository postRepo,
            CommentRepository commentRepo,
            MessageRepository messageRepo,
            FriendRequestRepository friendRequestRepo,
            String usersFile,
            String postsFile,
            String commentsFile,
            String messagesFile,
            String friendRequestsFile) {

        PerformanceLogger.PerformanceMetrics metrics = performanceLogger.startOperation(
                "Load All Data", "parallelStream");

        try {
            // Load users
            logger.info("Loading users using parallelStream");
            List<User> users = fileReaderService.readUsersFromFile(usersFile);
            users.parallelStream().forEach(u -> {
                if (userRepo.add(u)) {
                    metrics.itemsProcessed++;
                }
            });
            performanceLogger.logProcessing("Users", users.size(), metrics.itemsProcessed);

            // Load posts
            logger.info("Loading posts using parallelStream");
            List<Post> posts = fileReaderService.readPostsFromJsonFile(postsFile);
            posts.parallelStream().forEach(p -> {
                if (postRepo.add(p)) {
                    metrics.itemsProcessed++;
                }
            });
            performanceLogger.logProcessing("Posts", posts.size(), posts.size());

            // Load comments
            logger.info("Loading comments using parallelStream");
            List<Comment> comments = fileReaderService.readCommentsFromJsonFile(commentsFile);
            comments.parallelStream().forEach(c -> {
                if (commentRepo.add(c)) {
                    metrics.itemsProcessed++;
                }
            });
            performanceLogger.logProcessing("Comments", comments.size(), comments.size());

            // Load messages
            logger.info("Loading messages using parallelStream");
            List<Message> messages = fileReaderService.readMessagesFromFile(messagesFile);
            messages.parallelStream().forEach(m -> {
                if (messageRepo.add(m)) {
                    metrics.itemsProcessed++;
                }
            });
            performanceLogger.logProcessing("Messages", messages.size(), messages.size());

            // Load friend requests
            logger.info("Loading friend requests using parallelStream");
            List<FriendRequest> requests = fileReaderService.readFriendRequestsFromFile(friendRequestsFile);
            requests.parallelStream().forEach(r -> {
                if (friendRequestRepo.add(r)) {
                    metrics.itemsProcessed++;
                }
            });
            performanceLogger.logProcessing("FriendRequests", requests.size(), requests.size());

            performanceLogger.endOperation(metrics);
            logger.info("✓ Successfully loaded all data using parallelStream");

        } catch (Exception e) {
            logger.error("Error in parallelStream loading: {}", e.getMessage(), e);
            performanceLogger.recordError(metrics, e);
        }
    }
}