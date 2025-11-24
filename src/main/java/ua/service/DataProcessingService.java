package ua.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.model.Post;
import ua.model.User;
import ua.repository.PostRepository;
import ua.repository.UserRepository;
import ua.util.PerformanceLogger;

import java.util.*;
import java.util.concurrent.*;

/**
 * Service for processing data using ExecutorService with Runnable and Callable
 */
public class DataProcessingService {
    private static final Logger logger = LoggerFactory.getLogger(DataProcessingService.class);
    private final ExecutorService executorService;
    private final PerformanceLogger performanceLogger;

    public DataProcessingService(int threadPoolSize, PerformanceLogger performanceLogger) {
        this.executorService = Executors.newFixedThreadPool(threadPoolSize);
        this.performanceLogger = performanceLogger;
        logger.info("Initialized DataProcessingService with {} threads", threadPoolSize);
    }

    /**
     * Filter users by domain using ExecutorService
     */
    public List<User> filterUsersByDomainAsync(UserRepository userRepository, String domain) {
        PerformanceLogger.PerformanceMetrics metrics = performanceLogger.startOperation(
                "Filter Users by Domain: " + domain, "ExecutorService");

        List<User> result = Collections.synchronizedList(new ArrayList<>());

        try {
            List<User> allUsers = userRepository.getAll();
            int batchSize = Math.max(1, allUsers.size() / 4);
            performanceLogger.logBatchStart("FilterUsers", batchSize);

            List<Future<?>> futures = new ArrayList<>();

            for (int i = 0; i < allUsers.size(); i += batchSize) {
                int end = Math.min(i + batchSize, allUsers.size());
                List<User> batch = allUsers.subList(i, end);

                Runnable task = () -> {
                    try {
                        performanceLogger.logThreadInfo("FilterUsers");
                        logger.debug("Processing batch of {} users in thread {}", batch.size(), Thread.currentThread().getName());

                        for (User user : batch) {
                            if (user.getEmail().endsWith("@" + domain)) {
                                result.add(user);
                                metrics.itemsProcessed++;
                            }
                        }
                        performanceLogger.logProcessing("FilterUsers", allUsers.size(), metrics.itemsProcessed);
                    } catch (Exception e) {
                        logger.error("Error processing batch: {}", e.getMessage(), e);
                    }
                };

                futures.add(executorService.submit(task));
            }

            for (Future<?> future : futures) {
                try {
                    future.get(30, TimeUnit.SECONDS);
                } catch (TimeoutException e) {
                    logger.error("Timeout waiting for task: {}", e.getMessage());
                    future.cancel(true);
                }
            }

            metrics.result = result.size() + " users";
            performanceLogger.endOperation(metrics);
            logger.info("✓ Filtered {} users by domain '{}'", result.size(), domain);

        } catch (Exception e) {
            logger.error("Error filtering users: {}", e.getMessage(), e);
            performanceLogger.recordError(metrics, e);
        }

        return result;
    }

    /**
     * Count posts by user using Callable
     */
    public Map<User, Long> countPostsByUserAsync(PostRepository postRepository) {
        PerformanceLogger.PerformanceMetrics metrics = performanceLogger.startOperation(
                "Count Posts by User", "ExecutorService (Callable)");

        Map<User, Long> result = new ConcurrentHashMap<>();

        try {
            List<Post> allPosts = postRepository.getAll();
            Set<User> uniqueUsers = ConcurrentHashMap.newKeySet();

            // First, collect unique users
            allPosts.parallelStream()
                    .map(Post::getAuthor)
                    .forEach(uniqueUsers::add);

            List<Future<Map.Entry<User, Long>>> futures = new ArrayList<>();

            for (User user : uniqueUsers) {
                Callable<Map.Entry<User, Long>> task = () -> {
                    try {
                        performanceLogger.logThreadInfo("CountPostsByUser");
                        logger.debug("Counting posts for user: {}", user.getName());

                        long count = allPosts.parallelStream()
                                .filter(p -> p.getAuthor().equals(user))
                                .count();

                        metrics.itemsProcessed++;
                        return new AbstractMap.SimpleEntry<>(user, count);
                    } catch (Exception e) {
                        logger.error("Error counting posts for user {}: {}", user.getName(), e.getMessage(), e);
                        return null;
                    }
                };

                futures.add(executorService.submit(task));
            }

            for (Future<Map.Entry<User, Long>> future : futures) {
                try {
                    Map.Entry<User, Long> entry = future.get(30, TimeUnit.SECONDS);
                    if (entry != null) {
                        result.put(entry.getKey(), entry.getValue());
                    }
                } catch (TimeoutException e) {
                    logger.error("Timeout waiting for counting task: {}", e.getMessage());
                    future.cancel(true);
                } catch (ExecutionException e) {
                    logger.error("Execution error: {}", e.getMessage(), e);
                }
            }

            metrics.result = result.size() + " users counted";
            performanceLogger.endOperation(metrics);
            logger.info("✓ Counted posts for {} users", result.size());

        } catch (Exception e) {
            logger.error("Error in countPostsByUserAsync: {}", e.getMessage(), e);
            performanceLogger.recordError(metrics, e);
        }

        return result;
    }

    /**
     * Find posts by keyword using ExecutorService
     */
    public List<Post> findPostsByKeywordAsync(PostRepository postRepository, String keyword) {
        PerformanceLogger.PerformanceMetrics metrics = performanceLogger.startOperation(
                "Find Posts by Keyword: " + keyword, "ExecutorService");

        List<Post> result = Collections.synchronizedList(new ArrayList<>());

        try {
            List<Post> allPosts = postRepository.getAll();
            int batchSize = Math.max(1, allPosts.size() / 4);
            performanceLogger.logBatchStart("FindPosts", batchSize);

            List<Future<?>> futures = new ArrayList<>();
            String searchKeyword = keyword.toLowerCase();

            for (int i = 0; i < allPosts.size(); i += batchSize) {
                int end = Math.min(i + batchSize, allPosts.size());
                List<Post> batch = allPosts.subList(i, end);

                Runnable task = () -> {
                    try {
                        performanceLogger.logThreadInfo("FindPosts");
                        logger.debug("Searching in batch of {} posts", batch.size());

                        for (Post post : batch) {
                            if (post.getContent().toLowerCase().contains(searchKeyword)) {
                                result.add(post);
                                metrics.itemsProcessed++;
                            }
                        }
                    } catch (Exception e) {
                        logger.error("Error searching posts: {}", e.getMessage(), e);
                    }
                };

                futures.add(executorService.submit(task));
            }

            for (Future<?> future : futures) {
                try {
                    future.get(30, TimeUnit.SECONDS);
                } catch (TimeoutException e) {
                    logger.error("Timeout waiting for search task: {}", e.getMessage());
                    future.cancel(true);
                }
            }

            metrics.result = result.size() + " posts found";
            performanceLogger.endOperation(metrics);
            logger.info("✓ Found {} posts with keyword '{}'", result.size(), keyword);

        } catch (Exception e) {
            logger.error("Error finding posts: {}", e.getMessage(), e);
            performanceLogger.recordError(metrics, e);
        }

        return result;
    }

    public void shutdown() {
        logger.info("Shutting down ExecutorService");
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                logger.warn("ExecutorService did not terminate in time");
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            logger.error("Interrupted while waiting for ExecutorService termination: {}", e.getMessage());
            executorService.shutdownNow();
        }
    }
}