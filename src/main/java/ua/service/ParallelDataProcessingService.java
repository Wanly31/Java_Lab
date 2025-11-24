package ua.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.model.Post;
import ua.model.User;
import ua.repository.PostRepository;
import ua.repository.UserRepository;
import ua.util.PerformanceLogger;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Service for processing data using CompletableFuture for async operations
 */
public class ParallelDataProcessingService {
    private static final Logger logger = LoggerFactory.getLogger(ParallelDataProcessingService.class);
    private final PerformanceLogger performanceLogger;

    public ParallelDataProcessingService(PerformanceLogger performanceLogger) {
        this.performanceLogger = performanceLogger;
        logger.info("Initialized ParallelDataProcessingService");
    }

    /**
     * Filter users by domain using CompletableFuture
     */
    public CompletableFuture<List<User>> filterUsersByDomainAsync(UserRepository userRepository, String domain) {
        PerformanceLogger.PerformanceMetrics metrics = performanceLogger.startOperation(
                "Filter Users by Domain: " + domain, "CompletableFuture");

        return CompletableFuture.supplyAsync(() -> {
            try {
                performanceLogger.logThreadInfo("FilterUsersAsync");
                logger.debug("Starting async filter for domain: {}", domain);

                List<User> allUsers = userRepository.getAll();
                List<User> filtered = allUsers.parallelStream()
                        .filter(u -> {
                            boolean match = u.getEmail().endsWith("@" + domain);
                            if (match) metrics.itemsProcessed++;
                            return match;
                        })
                        .collect(Collectors.toList());

                metrics.result = filtered.size() + " users";
                return filtered;
            } catch (Exception e) {
                logger.error("Error filtering users: {}", e.getMessage(), e);
                throw new RuntimeException(e);
            }
        }).handle((result, ex) -> {
            if (ex != null) {
                logger.error("Error in filterUsersByDomainAsync: {}", ex.getMessage(), ex);
                performanceLogger.recordError(metrics, (Exception) ex);
                return new ArrayList<>();
            } else {
                performanceLogger.endOperation(metrics);
                logger.info("✓ Filtered {} users by domain '{}'", result.size(), domain);
                return result;
            }
        });
    }

    /**
     * Count posts by user and get statistics using CompletableFuture
     */
    public CompletableFuture<Map<User, Long>> countPostsByUserAsync(PostRepository postRepository) {
        PerformanceLogger.PerformanceMetrics metrics = performanceLogger.startOperation(
                "Count Posts by User", "CompletableFuture");

        return CompletableFuture.supplyAsync(() -> {
            try {
                performanceLogger.logThreadInfo("CountPostsAsync");
                logger.debug("Starting async post count by user");

                List<Post> allPosts = postRepository.getAll();
                Map<User, Long> counts = allPosts.parallelStream()
                        .collect(Collectors.groupingByConcurrent(
                                Post::getAuthor,
                                Collectors.counting()
                        ));

                metrics.itemsProcessed = counts.size();
                metrics.result = counts.size() + " users processed";
                return counts;
            } catch (Exception e) {
                logger.error("Error counting posts: {}", e.getMessage(), e);
                throw new RuntimeException(e);
            }
        }).exceptionally(ex -> {
            logger.error("Exception in countPostsByUserAsync: {}", ex.getMessage(), ex);
            performanceLogger.recordError(metrics, (Exception) ex);
            return new HashMap<>();
        }).thenApply(result -> {
            if (!result.isEmpty()) {
                performanceLogger.endOperation(metrics);
                logger.info("✓ Counted posts for {} users", result.size());
            }
            return result;
        });
    }

    /**
     * Find posts by keyword using CompletableFuture
     */
    public CompletableFuture<List<Post>> findPostsByKeywordAsync(PostRepository postRepository, String keyword) {
        PerformanceLogger.PerformanceMetrics metrics = performanceLogger.startOperation(
                "Find Posts by Keyword: " + keyword, "CompletableFuture");

        return CompletableFuture.supplyAsync(() -> {
            try {
                performanceLogger.logThreadInfo("FindPostsAsync");
                logger.debug("Starting async search for keyword: {}", keyword);

                String searchKeyword = keyword.toLowerCase();
                List<Post> allPosts = postRepository.getAll();
                List<Post> found = allPosts.parallelStream()
                        .filter(p -> {
                            boolean match = p.getContent().toLowerCase().contains(searchKeyword);
                            if (match) metrics.itemsProcessed++;
                            return match;
                        })
                        .collect(Collectors.toList());

                metrics.result = found.size() + " posts found";
                return found;
            } catch (Exception e) {
                logger.error("Error finding posts: {}", e.getMessage(), e);
                throw new RuntimeException(e);
            }
        }).handle((result, ex) -> {
            if (ex != null) {
                logger.error("Error in findPostsByKeywordAsync: {}", ex.getMessage(), ex);
                performanceLogger.recordError(metrics, (Exception) ex);
                return new ArrayList<>();
            } else {
                performanceLogger.endOperation(metrics);
                logger.info("✓ Found {} posts with keyword '{}'", result.size(), keyword);
                return result;
            }
        });
    }

    /**
     * Combined operation: get user and count their posts
     */
    public CompletableFuture<Map<String, Object>> getUserWithPostCountAsync(
            UserRepository userRepository, PostRepository postRepository, String userName) {

        PerformanceLogger.PerformanceMetrics metrics = performanceLogger.startOperation(
                "Get User with Post Count: " + userName, "CompletableFuture");

        CompletableFuture<User> getUserFuture = CompletableFuture.supplyAsync(() -> {
            try {
                performanceLogger.logThreadInfo("GetUser");
                logger.debug("Getting user: {}", userName);
                return userRepository.getAll().stream()
                        .filter(u -> u.getName().equals(userName))
                        .findFirst()
                        .orElse(null);
            } catch (Exception e) {
                logger.error("Error getting user: {}", e.getMessage(), e);
                throw new RuntimeException(e);
            }
        });

        CompletableFuture<Long> getPostCountFuture = CompletableFuture.supplyAsync(() -> {
            try {
                performanceLogger.logThreadInfo("CountUserPosts");
                logger.debug("Counting posts for user: {}", userName);
                List<Post> allPosts = postRepository.getAll();
                return allPosts.parallelStream()
                        .filter(p -> p.getAuthor().getName().equals(userName))
                        .count();
            } catch (Exception e) {
                logger.error("Error counting posts: {}", e.getMessage(), e);
                throw new RuntimeException(e);
            }
        });

        return getUserFuture.thenCombine(getPostCountFuture, (user, postCount) -> {
            Map<String, Object> result = new HashMap<>();
            result.put("user", user);
            result.put("postCount", postCount);
            metrics.itemsProcessed = 2;
            metrics.result = "User: " + userName + ", Posts: " + postCount;
            performanceLogger.endOperation(metrics);
            logger.info("✓ Retrieved user '{}' with {} posts", userName, postCount);
            return result;
        }).exceptionally(ex -> {
            logger.error("Error in getUserWithPostCountAsync: {}", ex.getMessage(), ex);
            performanceLogger.recordError(metrics, (Exception) ex);
            return new HashMap<>();
        });
    }
}