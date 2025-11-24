package ua;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.config.AppConfig;
import ua.model.*;
import ua.repository.*;
import ua.service.*;
import ua.util.PerformanceLogger;
import ua.util.PostUtils;
import ua.util.CommentUtils;
import ua.util.FriendRequestUtils;
import ua.exceptions.InvalidDataException;
import ua.exceptions.DataSerializationException;
import ua.persistance.PersistenceManager;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Main class demonstrating validation, serialization, and parallel data processing
 */
public class Main {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        logger.info("╔════════════════════════════════════════════════════════════════╗");
        logger.info("║     COMPREHENSIVE JAVA APPLICATION DEMONSTRATION               ║");
        logger.info("║  - Validation & Serialization (LR 7)                            ║");
        logger.info("║  - Parallel Data Processing (LR 8)                              ║");
        logger.info("╚════════════════════════════════════════════════════════════════╝");

        try {
            // ========== PHASE 0: BASIC VALIDATION & SERIALIZATION ==========
            phase0_ValidationAndSerialization();

            // ========== PHASE 1: PARALLEL DATA LOADING ==========
            phase1_ParallelDataLoading();

            // ========== PHASE 2: DATA PROCESSING COMPARISON ==========
            phase2_DataProcessingComparison();

            // ========== PHASE 3: COMBINED ASYNC OPERATIONS ==========
            phase3_CombinedAsyncOperations();

            // ========== PHASE 4: SUMMARY ==========
            phase4_FinalSummary();

            logger.info("╔════════════════════════════════════════════════════════════════╗");
            logger.info("║          APPLICATION COMPLETED SUCCESSFULLY ✓                 ║");
            logger.info("╚════════════════════════════════════════════════════════════════╝");

        } catch (Exception e) {
            logger.error("Fatal error: {}", e.getMessage(), e);
        }
    }

    /**
     * PHASE 0: VALIDATION AND SERIALIZATION (from LR 7)
     */
    private static void phase0_ValidationAndSerialization() {
        logger.info("\n╔════════════════════════════════════════════════════════════════╗");
        logger.info("║ PHASE 0: VALIDATION & SERIALIZATION (LR 7)                      ║");
        logger.info("╚════════════════════════════════════════════════════════════════╝");

        try {
            // Initialize services
            AppConfig config = new AppConfig();
            PersistenceManager persistenceManager = new PersistenceManager(config);

            // Create validated test data
            List<User> users = createValidatedTestUsers(config);
            List<Post> posts = createValidatedTestPosts(users, config);

            logger.info("✓ Created {} validated users and {} validated posts",
                    users.size(), posts.size());

            // Demonstrate serialization
            demonstrateSerialization(persistenceManager, users, posts);

            // Demonstrate deserialization
            demonstrateDeserialization(persistenceManager, users, posts);

            logger.info("✓ Phase 0 completed: Validation & Serialization");

        } catch (Exception e) {
            logger.error("✗ Phase 0 failed: {}", e.getMessage(), e);
        }
    }

    /**
     * PHASE 1: PARALLEL DATA LOADING (using CompletableFuture & parallelStream)
     */
    private static void phase1_ParallelDataLoading() {
        logger.info("\n╔════════════════════════════════════════════════════════════════╗");
        logger.info("║ PHASE 1: PARALLEL DATA LOADING (CompletableFuture & Stream)     ║");
        logger.info("╚════════════════════════════════════════════════════════════════╝");

        try {
            // Initialize repositories
            UserRepository userRepository = new UserRepository();
            PostRepository postRepository = new PostRepository();
            CommentRepository commentRepository = new CommentRepository();
            MessageRepository messageRepository = new MessageRepository();
            FriendRequestRepository friendRequestRepository = new FriendRequestRepository();

            // Initialize services
            FileReaderService fileReaderService = new FileReaderService();
            PerformanceLogger performanceLogger = new PerformanceLogger();
            ParallelFileLoaderService loaderService = new ParallelFileLoaderService(
                    fileReaderService, performanceLogger);

            // Define file paths
            String usersFile = "src/main/resources/users.txt";
            String postsFile = "src/main/resources/posts.json";
            String commentsFile = "src/main/resources/comments.json";
            String messagesFile = "src/main/resources/messages.txt";
            String friendRequestsFile = "src/main/resources/friend_requests.txt";

            // Load using CompletableFuture (async approach)
            logger.info("▶ Loading data using CompletableFuture...");
            loaderService.loadAllDataAsyncApproach(
                    userRepository, postRepository, commentRepository,
                    messageRepository, friendRequestRepository,
                    usersFile, postsFile, commentsFile, messagesFile, friendRequestsFile);

            // If async loading failed, try parallelStream
            if (userRepository.isEmpty()) {
                logger.info("▶ Fallback: Loading data using parallelStream...");
                loaderService.loadAllDataParallelStreamApproach(
                        userRepository, postRepository, commentRepository,
                        messageRepository, friendRequestRepository,
                        usersFile, postsFile, commentsFile, messagesFile, friendRequestsFile);
            }

            // Log summary
            logger.info("✓ Data Loading Summary:");
            logger.info("  - Users: {}", userRepository.size());
            logger.info("  - Posts: {}", postRepository.size());
            logger.info("  - Comments: {}", commentRepository.size());
            logger.info("  - Messages: {}", messageRepository.size());
            logger.info("  - Friend Requests: {}", friendRequestRepository.size());

            logger.info("✓ Phase 1 completed: Parallel Data Loading");

            // Store for next phases
            GLOBAL_USER_REPO = userRepository;
            GLOBAL_POST_REPO = postRepository;

        } catch (Exception e) {
            logger.error("✗ Phase 1 failed: {}", e.getMessage(), e);
        }
    }

    /**
     * PHASE 2: DATA PROCESSING COMPARISON (parallelStream vs ExecutorService vs CompletableFuture)
     */
    private static void phase2_DataProcessingComparison() {
        logger.info("\n╔════════════════════════════════════════════════════════════════╗");
        logger.info("║ PHASE 2: DATA PROCESSING COMPARISON (3 Approaches)              ║");
        logger.info("╚════════════════════════════════════════════════════════════════╝");

        if (GLOBAL_USER_REPO == null || GLOBAL_POST_REPO == null) {
            logger.warn("⚠ Skipping Phase 2: No data loaded from Phase 1");
            return;
        }

        try {
            PerformanceLogger performanceLogger = new PerformanceLogger();
            DataProcessingService executorService = new DataProcessingService(4, performanceLogger);
            ParallelDataProcessingService cfService = new ParallelDataProcessingService(performanceLogger);

            if (GLOBAL_USER_REPO.size() > 0) {
                // ===== OPERATION 1: FILTER USERS BY DOMAIN =====
                logger.info("\n--- Operation 1: Filter Users by Domain (gmail.com) ---");
                compareApproaches_FilterUsers(performanceLogger, executorService, cfService);
            }

            if (GLOBAL_POST_REPO.size() > 0) {
                // ===== OPERATION 2: COUNT POSTS BY USER =====
                logger.info("\n--- Operation 2: Count Posts by User ---");
                compareApproaches_CountPosts(performanceLogger, executorService, cfService);

                // ===== OPERATION 3: SEARCH BY KEYWORD =====
                logger.info("\n--- Operation 3: Search Posts by Keyword ---");
                compareApproaches_SearchPosts(performanceLogger, executorService, cfService);
            }

            executorService.shutdown();
            logger.info("✓ Phase 2 completed: Data Processing Comparison");

        } catch (Exception e) {
            logger.error("✗ Phase 2 failed: {}", e.getMessage(), e);
        }
    }

    /**
     * PHASE 3: COMBINED ASYNC OPERATIONS
     */
    private static void phase3_CombinedAsyncOperations() {
        logger.info("\n╔════════════════════════════════════════════════════════════════╗");
        logger.info("║ PHASE 3: COMBINED ASYNC OPERATIONS (thenCombine)                ║");
        logger.info("╚════════════════════════════════════════════════════════════════╝");

        if (GLOBAL_USER_REPO == null || GLOBAL_POST_REPO == null) {
            logger.warn("⚠ Skipping Phase 3: No data loaded");
            return;
        }

        try {
            PerformanceLogger performanceLogger = new PerformanceLogger();
            ParallelDataProcessingService cfService = new ParallelDataProcessingService(performanceLogger);

            if (GLOBAL_USER_REPO.size() > 0) {
                User firstUser = GLOBAL_USER_REPO.getAll().get(0);
                logger.info("Getting combined info for user: {}", firstUser.getName());

                CompletableFuture<Map<String, Object>> combined = cfService.getUserWithPostCountAsync(
                        GLOBAL_USER_REPO, GLOBAL_POST_REPO, firstUser.getName());

                Map<String, Object> result = combined.join();
                logger.info("✓ Combined result: {}", result);
            }

            logger.info("✓ Phase 3 completed: Combined Async Operations");

        } catch (Exception e) {
            logger.error("✗ Phase 3 failed: {}", e.getMessage(), e);
        }
    }

    /**
     * PHASE 4: FINAL SUMMARY
     */
    private static void phase4_FinalSummary() {
        logger.info("\n╔════════════════════════════════════════════════════════════════╗");
        logger.info("║ PHASE 4: FINAL SUMMARY                                          ║");
        logger.info("╚════════════════════════════════════════════════════════════════╝");

        logger.info("✓ FINAL STATISTICS:");
        if (GLOBAL_USER_REPO != null) {
            logger.info("  - Users loaded: {}", GLOBAL_USER_REPO.size());
        }
        if (GLOBAL_POST_REPO != null) {
            logger.info("  - Posts loaded: {}", GLOBAL_POST_REPO.size());
        }

        logger.info("\n✓ KEY ACHIEVEMENTS:");
        logger.info("  ✓ Parallel data loading with CompletableFuture");
        logger.info("  ✓ Data processing with ExecutorService (Runnable/Callable)");
        logger.info("  ✓ Async operations with CompletableFuture");
        logger.info("  ✓ Performance comparison of 3 approaches");
        logger.info("  ✓ Comprehensive error handling and logging");
        logger.info("  ✓ Thread-safe collections usage");
    }

    // ======================== COMPARISON METHODS ========================

    private static void compareApproaches_FilterUsers(
            PerformanceLogger performanceLogger,
            DataProcessingService executorService,
            ParallelDataProcessingService cfService) {

        String domain = "gmail.com";
        Map<String, PerformanceLogger.PerformanceMetrics> results = new HashMap<>();

        // Approach 1: parallelStream
        PerformanceLogger.PerformanceMetrics ps = performanceLogger.startOperation(
                "Filter Users by Domain", "parallelStream");
        List<User> filteredPS = GLOBAL_USER_REPO.findByDomain(domain);
        ps.itemsProcessed = filteredPS.size();
        ps.result = filteredPS.size() + " users";
        performanceLogger.endOperation(ps);
        results.put("parallelStream", ps);

        // Approach 2: ExecutorService
        List<User> filteredES = executorService.filterUsersByDomainAsync(GLOBAL_USER_REPO, domain);
        results.put("ExecutorService",
                performanceLogger.getMetrics().getOrDefault(
                        "Filter Users by Domain: " + domain + "_ExecutorService",
                        new PerformanceLogger.PerformanceMetrics("Filter", "ExecutorService")));

        // Approach 3: CompletableFuture
        CompletableFuture<List<User>> filteredCF = cfService.filterUsersByDomainAsync(GLOBAL_USER_REPO, domain);
        List<User> cfResults = filteredCF.join();
        results.put("CompletableFuture",
                performanceLogger.getMetrics().getOrDefault(
                        "Filter Users by Domain: " + domain + "_CompletableFuture",
                        new PerformanceLogger.PerformanceMetrics("Filter", "CompletableFuture")));

        performanceLogger.compareResults("Filter Users by Domain", results);
    }

    private static void compareApproaches_CountPosts(
            PerformanceLogger performanceLogger,
            DataProcessingService executorService,
            ParallelDataProcessingService cfService) {

        Map<String, PerformanceLogger.PerformanceMetrics> results = new HashMap<>();

        // Approach 1: parallelStream
        PerformanceLogger.PerformanceMetrics ps = performanceLogger.startOperation(
                "Count Posts by User", "parallelStream");
        Map<User, Long> countPS = GLOBAL_POST_REPO.countByUser();
        ps.itemsProcessed = countPS.size();
        ps.result = countPS.size() + " users";
        performanceLogger.endOperation(ps);
        results.put("parallelStream", ps);

        // Approach 2: ExecutorService
        Map<User, Long> countES = executorService.countPostsByUserAsync(GLOBAL_POST_REPO);
        results.put("ExecutorService",
                performanceLogger.getMetrics().getOrDefault(
                        "Count Posts by User_ExecutorService (Callable)",
                        new PerformanceLogger.PerformanceMetrics("Count", "ExecutorService")));

        // Approach 3: CompletableFuture
        CompletableFuture<Map<User, Long>> countCF = cfService.countPostsByUserAsync(GLOBAL_POST_REPO);
        Map<User, Long> cfCount = countCF.join();
        results.put("CompletableFuture",
                performanceLogger.getMetrics().getOrDefault(
                        "Count Posts by User_CompletableFuture",
                        new PerformanceLogger.PerformanceMetrics("Count", "CompletableFuture")));

        performanceLogger.compareResults("Count Posts by User", results);
    }

    private static void compareApproaches_SearchPosts(
            PerformanceLogger performanceLogger,
            DataProcessingService executorService,
            ParallelDataProcessingService cfService) {

        String keyword = "test";
        Map<String, PerformanceLogger.PerformanceMetrics> results = new HashMap<>();

        // Approach 1: parallelStream
        PerformanceLogger.PerformanceMetrics ps = performanceLogger.startOperation(
                "Search Posts by Keyword", "parallelStream");
        List<Post> searchPS = GLOBAL_POST_REPO.findByContentKeyword(keyword);
        ps.itemsProcessed = searchPS.size();
        ps.result = searchPS.size() + " posts";
        performanceLogger.endOperation(ps);
        results.put("parallelStream", ps);

        // Approach 2: ExecutorService
        List<Post> searchES = executorService.findPostsByKeywordAsync(GLOBAL_POST_REPO, keyword);
        results.put("ExecutorService",
                performanceLogger.getMetrics().getOrDefault(
                        "Find Posts by Keyword: " + keyword + "_ExecutorService",
                        new PerformanceLogger.PerformanceMetrics("Search", "ExecutorService")));

        // Approach 3: CompletableFuture
        CompletableFuture<List<Post>> searchCF = cfService.findPostsByKeywordAsync(GLOBAL_POST_REPO, keyword);
        List<Post> cfSearched = searchCF.join();
        results.put("CompletableFuture",
                performanceLogger.getMetrics().getOrDefault(
                        "Find Posts by Keyword: " + keyword + "_CompletableFuture",
                        new PerformanceLogger.PerformanceMetrics("Search", "CompletableFuture")));

        performanceLogger.compareResults("Search Posts by Keyword", results);
    }

    // ======================== HELPER METHODS (from LR 7) ========================

    private static List<User> createValidatedTestUsers(AppConfig config) {
        int userCount = config.getTestDataCount("user");
        List<User> users = new ArrayList<>();

        String[] usernames = {"alice", "bob", "charlie", "diana", "eve", "frank", "grace"};
        String[] domains = {"example.com", "test.org", "demo.net", "sample.edu"};

        for (int i = 0; i < userCount; i++) {
            try {
                String username = usernames[i % usernames.length] + (i > usernames.length - 1 ? i : "");
                String domain = domains[new java.util.Random().nextInt(domains.length)];
                String email = username + "@" + domain;
                LocalDate registrationDate = LocalDate.now().minusDays(new java.util.Random().nextInt(365));
                User user = new User(username, email, registrationDate);
                users.add(user);
            } catch (InvalidDataException e) {
                logger.warn("Failed to create test user: {}", e.getMessage());
            }
        }

        return users;
    }

    private static List<Post> createValidatedTestPosts(List<User> users, AppConfig config) {
        int postCount = config.getTestDataCount("post");
        List<Post> posts = new ArrayList<>();

        String[] contents = {
                "Hello world! This is my first post.",
                "Beautiful day today!",
                "Learning Java is fun!",
                "Concurrent programming challenges",
                "Stream API is powerful!"
        };

        for (int i = 0; i < postCount && i < contents.length && !users.isEmpty(); i++) {
            try {
                User author = users.get(new java.util.Random().nextInt(users.size()));
                LocalDate postDate = LocalDate.now().minusDays(new java.util.Random().nextInt(30));
                Post post = new Post(author, contents[i], postDate);
                posts.add(post);
            } catch (InvalidDataException e) {
                logger.warn("Failed to create test post: {}", e.getMessage());
            }
        }

        return posts;
    }

    private static void demonstrateSerialization(PersistenceManager manager, List<User> users, List<Post> posts)
            throws DataSerializationException {
        logger.info("▶ Serializing data...");
        manager.save(users, "users", User.class, "JSON");
        manager.save(posts, "posts", Post.class, "JSON");
        logger.info("✓ Serialization completed");
    }

    private static void demonstrateDeserialization(PersistenceManager manager, List<User> users, List<Post> posts)
            throws DataSerializationException {
        logger.info("▶ Deserializing data...");
        List<User> loadedUsers = manager.load("users", User.class, "JSON");
        List<Post> loadedPosts = manager.load("posts", Post.class, "JSON");
        logger.info("✓ Deserialization completed: {} users, {} posts", loadedUsers.size(), loadedPosts.size());
    }

    // Global storage for repositories
    private static UserRepository GLOBAL_USER_REPO = null;
    private static PostRepository GLOBAL_POST_REPO = null;
}