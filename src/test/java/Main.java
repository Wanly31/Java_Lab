package ua;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.config.AppConfig;
import ua.model.User;
import ua.model.Post;
import ua.model.Comment;
import ua.model.Message;
import ua.model.FriendRequest;
import ua.repository.UserRepository;
import ua.repository.PostRepository;
import ua.repository.GenericReppository;
import ua.util.PostUtils;
import ua.util.CommentUtils;
import ua.util.FriendRequestUtils;
import ua.exceptions.InvalidDataException;
import ua.service.FileReaderService;
import ua.persistance.PersistenceManager;
import ua.exceptions.DataSerializationException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class Main {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        logger.info("Starting Enhanced Validation Demo Application");

        // === NEW: COMPREHENSIVE VALIDATION DEMONSTRATION ===
        demonstrateValidationFunctionality();

        // === ENHANCED: EXISTING FUNCTIONALITY WITH NEW VALIDATION ===
        demonstrateExistingFunctionality();

        // === JACKSON SERIALIZATION DEMO ===
        try {
            AppConfig config = new AppConfig();
            config.logConfiguration();

            PersistenceManager persistenceManager = new PersistenceManager(config);
            logger.info("Persistence manager initialized");

            // Create test data with validation
            List<User> users = createValidatedTestUsers(config);
            List<Post> posts = createValidatedTestPosts(users, config);

            // Demonstration of serialization
            demonstrateSerialization(persistenceManager, users, posts);

            // Demonstration of deserialization
            demonstrateDeserialization(persistenceManager, users, posts);

            // Demonstration of error handling
            demonstrateErrorHandling(persistenceManager);

            logger.info("Enhanced validation demo completed successfully");

        } catch (Exception e) {
            logger.error("Enhanced validation demo failed: {}", e.getMessage(), e);
        }
    }

    /**
     * NEW METHOD: Demonstrates comprehensive validation functionality
     */
    private static void demonstrateValidationFunctionality() {
        System.out.println("\n=== COMPREHENSIVE VALIDATION DEMONSTRATION ===");
        logger.info("Starting comprehensive validation demonstration");

        // Initialize repositories
        UserRepository userRepo = new UserRepository();
        PostRepository postRepo = new PostRepository();
        GenericReppository<Message> messageRepo = new GenericReppository<>(
                msg -> msg.getSender().getName() + "->" + msg.getReceiver().getName(), "Message");
        GenericReppository<FriendRequest> friendRepo = new GenericReppository<>(
                req -> req.getSender().getName() + "->" + req.getReceiver().getName(), "FriendRequest");
        GenericReppository<Comment> commentRepo = new GenericReppository<>(
                comment -> comment.getPostId() + ":" + comment.getUser().getName(), "Comment");

        // === 1. DEMONSTRATE VALID OBJECT CREATION ===
        System.out.println("\n--- Creating Valid Objects ---");

        try {
            // Valid Users
            User validUser1 = new User("John Doe", "john.doe@example.com", LocalDate.of(2024, 1, 15));
            User validUser2 = new User("Jane Smith", "jane.smith@test.org", LocalDate.of(2024, 2, 20));

            System.out.println("✓ Successfully created valid users:");
            System.out.println("  " + validUser1);
            System.out.println("  " + validUser2);

            // Add valid users to repository
            userRepo.addWithValidation(validUser1);
            userRepo.addWithValidation(validUser2);
            System.out.println("✓ Successfully added users to repository");

            // Valid Post
            Post validPost = new Post(validUser1, "This is a great post about Java programming!", LocalDate.now().minusDays(1));
            System.out.println("✓ Successfully created valid post: " + validPost);
            postRepo.addWithValidation(validPost);

            // Valid Message
            Message validMessage = new Message(validUser1, validUser2, "Hello Jane! How are you?", LocalDate.now().minusDays(2));
            System.out.println("✓ Successfully created valid message: " + validMessage);
            messageRepo.addWithValidation(validMessage);

            // Valid FriendRequest
            FriendRequest validRequest = new FriendRequest(validUser1, validUser2, LocalDate.now().minusDays(3), "Let's connect!");
            System.out.println("✓ Successfully created valid friend request: " + validRequest);
            friendRepo.addWithValidation(validRequest);

            // Valid Comment
            Comment validComment = new Comment("post-123", validUser2, "Great article! Thanks for sharing.", LocalDate.now());
            System.out.println("✓ Successfully created valid comment: " + validComment);
            commentRepo.addWithValidation(validComment);

        } catch (InvalidDataException e) {
            System.out.println("✗ Unexpected validation error with valid data: " + e.getMessage());
            logger.error("Unexpected validation error with valid data", e);
        }

        // === 2. DEMONSTRATE INVALID OBJECT CREATION WITH MULTIPLE ERRORS ===
        System.out.println("\n--- Creating Invalid Objects (Multiple Errors) ---");

        // Invalid User with multiple errors
        try {
            User invalidUser = new User("", "invalid-email", LocalDate.now().plusDays(10));
        } catch (InvalidDataException e) {
            System.out.println("✓ Caught expected validation errors for User:");
            System.out.println("  Error: " + e.getMessage());
            for (String error : e.getValidationErrors()) {
                System.out.println("    - " + error);
            }
        }

        // Invalid Post with multiple errors
        try {
            Post invalidPost = new Post(null, "", LocalDate.now().plusDays(5));
        } catch (InvalidDataException e) {
            System.out.println("✓ Caught expected validation errors for Post:");
            System.out.println("  Error: " + e.getMessage());
        }

        // Invalid Message (self-message)
        try {
            User selfUser = new User("Self User", "self@example.com", LocalDate.now().minusDays(30));
            Message selfMessage = new Message(selfUser, selfUser, "Talking to myself", LocalDate.now());
        } catch (InvalidDataException e) {
            System.out.println("✓ Caught expected validation errors for self-Message:");
            System.out.println("  Error: " + e.getMessage());
        }

        // Invalid FriendRequest (self-request + future date)
        try {
            User futureUser = new User("Future User", "future@example.com", LocalDate.now().minusDays(10));
            FriendRequest selfRequest = new FriendRequest(futureUser, futureUser, LocalDate.now().plusDays(1), "");
        } catch (InvalidDataException e) {
            System.out.println("✓ Caught expected validation errors for invalid FriendRequest:");
            System.out.println("  Error: " + e.getMessage());
        }

        // Invalid Comment with multiple errors
        try {
            Comment invalidComment = new Comment("", null, "", LocalDate.now().plusDays(1));
        } catch (InvalidDataException e) {
            System.out.println("✓ Caught expected validation errors for Comment:");
            System.out.println("  Error: " + e.getMessage());
        }

        // === 3. DEMONSTRATE SETTER VALIDATION ON EXISTING OBJECTS ===
        System.out.println("\n--- Testing Setter Validation on Existing Objects ---");

        try {
            User existingUser = new User("Original Name", "original@example.com", LocalDate.now().minusYears(1));
            System.out.println("Created user: " + existingUser);

            // Test valid setter
            existingUser.setName("Updated Name");
            System.out.println("✓ Successfully updated name: " + existingUser);

            // Test invalid setter
            try {
                existingUser.setEmail("invalid-email-format");
            } catch (InvalidDataException e) {
                System.out.println("✓ Caught validation error on setter: " + e.getMessage());
            }

            // Test another invalid setter
            try {
                existingUser.setName("");
            } catch (InvalidDataException e) {
                System.out.println("✓ Caught validation error on name setter: " + e.getMessage());
            }

        } catch (InvalidDataException e) {
            System.out.println("✗ Unexpected error creating test user: " + e.getMessage());
        }

        // === 4. DEMONSTRATE REPOSITORY VALIDATION ===
        System.out.println("\n--- Testing Repository Validation ---");

        try {
            // Attempt to add null to repository
            userRepo.addWithValidation(null);
        } catch (InvalidDataException e) {
            System.out.println("✓ Repository correctly rejected null user: " + e.getMessage());
        }

        // === 5. DEMONSTRATE COMPLEX VALIDATION SCENARIOS ===
        System.out.println("\n--- Complex Validation Scenarios ---");

        try {
            // Create a user with edge case data
            User edgeCaseUser = new User("A", "a@b.co", LocalDate.of(1900, 1, 1));
            System.out.println("✓ Edge case user created successfully: " + edgeCaseUser);
        } catch (InvalidDataException e) {
            System.out.println("✗ Edge case user creation failed: " + e.getMessage());
        }

        try {
            // Create extremely long content
            StringBuilder longContent = new StringBuilder();
            for (int i = 0; i < 6000; i++) {
                longContent.append("a");
            }

            User testUser = new User("Test User", "test@example.com", LocalDate.now().minusDays(100));
            Post longPost = new Post(testUser, longContent.toString(), LocalDate.now());
        } catch (InvalidDataException e) {
            System.out.println("✓ Correctly rejected overly long content: " + e.getMessage());
        }

        // === 6. SHOW FINAL REPOSITORY STATES ===
        System.out.println("\n--- Final Repository States ---");
        System.out.println("Users in repository: " + userRepo.size());
        System.out.println("Posts in repository: " + postRepo.size());
        System.out.println("Messages in repository: " + messageRepo.size());
        System.out.println("Friend requests in repository: " + friendRepo.size());
        System.out.println("Comments in repository: " + commentRepo.size());

        System.out.println("\n=== VALIDATION DEMONSTRATION COMPLETED ===");
        logger.info("Comprehensive validation demonstration completed successfully");
    }

    /**
     * ENHANCED: Updated existing functionality to use new validation system
     */
    private static void demonstrateExistingFunctionality() {
        System.out.println("\n=== ENHANCED EXISTING FUNCTIONALITY WITH VALIDATION ===");

        // --- USERS WITH VALIDATION ---
        User user1 = null, user2 = null;
        try {
            user1 = new User("Ivan", "ivan@example.com", LocalDate.of(2025, 9, 16));
            user2 = new User("Anna", "anna@example.com", LocalDate.of(2025, 9, 16));

            System.out.println("Users:");
            System.out.println(user1);
            System.out.println(user2);
        } catch (InvalidDataException e) {
            System.out.println("Error creating users: " + e.getMessage());
            return; // Can't continue without users
        }

        // --- POSTS WITH VALIDATION ---
        Post post1 = null, post2 = null;
        try {
            post1 = new Post(user1, "Hello world!", LocalDate.of(2025, 9, 16));
            post2 = new Post(user2, "This is my first post", LocalDate.of(2025, 9, 16));

            System.out.println("\nPosts:");
            System.out.println(post1);
            System.out.println(post2);
        } catch (InvalidDataException e) {
            System.out.println("Error creating posts: " + e.getMessage());
        }

        // --- POST UTILS ---
        String formattedName = PostUtils.formatName("  ivan  ");
        System.out.println("\nFormatted name: " + formattedName);

        // Enhanced setter validation check
        if (post1 != null) {
            try {
                post1.setContent("");  // invalid
            } catch (InvalidDataException e) {
                System.out.println("Caught InvalidDataException for invalid post content: " + e.getMessage());
            }
        }

        // equals & hashCode
        if (post1 != null && user1 != null) {
            try {
                Post anotherPost = new Post(user1, "Hello world!", LocalDate.of(2025, 9, 16));
                System.out.println("\npost1 equals anotherPost? " + post1.equals(anotherPost));
            } catch (InvalidDataException e) {
                System.out.println("Error creating comparison post: " + e.getMessage());
            }
        }

        // --- COMMENTS WITH VALIDATION ---
        Comment comment1 = null, comment2 = null;
        try {
            comment1 = new Comment("Post1", user2, "Nice post!", LocalDate.now());
            comment2 = new Comment("Post1", user1, "Thanks!", LocalDate.now().minusDays(10));

            System.out.println("\nComments:");
            System.out.println(comment1);
            System.out.println(comment2);

            // --- COMMENT UTILS ---
            System.out.println("\nComment1 is recent? " + CommentUtils.isRecent(comment1.commentDate()));
            System.out.println("Comment2 is recent? " + CommentUtils.isRecent(comment2.commentDate()));
            System.out.println("Formatted comment1: " + CommentUtils.format(comment1));
        } catch (InvalidDataException e) {
            System.out.println("Error creating comments: " + e.getMessage());
        }

        // --- FRIEND REQUESTS WITH VALIDATION ---
        try {
            FriendRequest request = new FriendRequest(user1, user2, LocalDate.now(), "Let's be friends!");

            System.out.println("\nFriendRequest:");
            System.out.println(request);

            // --- FRIEND REQUEST UTILS ---
            System.out.println("\nFriendRequest is active? " + FriendRequestUtils.isActive(request));
            System.out.println("FriendRequest not self? " + FriendRequestUtils.isNotSelfRequest(user1, user2));
            System.out.println("Formatted request: " + FriendRequestUtils.format(request));

            // Enhanced validation check for self-request
            try {
                new FriendRequest(user1, user1, LocalDate.now(), "Self request");
            } catch (InvalidDataException e) {
                System.out.println("Caught InvalidDataException for invalid FriendRequest: " + e.getMessage());
            }
        } catch (InvalidDataException e) {
            System.out.println("Error creating friend request: " + e.getMessage());
        }

        // Enum demonstrations (unchanged)
        FriendRequest.FriendRequestStatus requestStatus = FriendRequest.FriendRequestStatus.PENDING;
        switch (requestStatus) {
            case PENDING -> System.out.println("The friend request is pending.");
            case ACCEPTED -> System.out.println("The friend request has been accepted.");
            case DECLINED -> System.out.println("The friend request has been declined.");
            case CANCELED -> System.out.println("The friend request was canceled.");
        }

        FriendRequest.FriendRequestStatus requestStatus1 = FriendRequest.FriendRequestStatus.CANCELED;
        String message = switch (requestStatus1) {
            case PENDING -> "Pending request...";
            case ACCEPTED -> "Accepted request!";
            case DECLINED -> "Declined request!";
            case CANCELED -> "Canceled request.";
        };
        System.out.println("Switch expression message: " + message);

        // File reading service with enhanced error handling
        FileReaderService fileReaderService = new FileReaderService();
        try {
            String path = Main.class.getClassLoader().getResource("user.txt").getPath();
            List<User> users = fileReaderService.readUsersFromFile(path);
            System.out.println("Users from file:");
            for (User user : users) {
                System.out.println(user);
            }
        } catch (InvalidDataException e) {
            System.out.println("InvalidDataException reading users: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("File not found or other error: " + e.getMessage());
        }
    }

    /**
     * ENHANCED: Create test users with validation handling
     */
    private static List<User> createValidatedTestUsers(AppConfig config) {
        int userCount = config.getTestDataCount("user");
        List<User> users = new ArrayList<>();

        String[] usernames = {"alice", "bob", "charlie", "diana", "eve", "frank", "grace"};
        String[] domains = {"example.com", "test.org", "demo.net", "sample.edu"};

        for (int i = 0; i < userCount; i++) {
            try {
                String username = usernames[i % usernames.length] + (i > usernames.length - 1 ? i : "");
                String domain = domains[ThreadLocalRandom.current().nextInt(domains.length)];
                String email = username + "@" + domain;

                LocalDate registrationDate = LocalDate.now()
                        .minusDays(ThreadLocalRandom.current().nextInt(365));

                User user = new User(username, email, registrationDate);
                users.add(user);
                logger.debug("Created validated test user: {}", user);
            } catch (InvalidDataException e) {
                logger.warn("Failed to create test user {}: {}", i, e.getMessage());
            }
        }

        return users;
    }

    /**
     * ENHANCED: Create test posts with validation handling
     */
    private static List<Post> createValidatedTestPosts(List<User> users, AppConfig config) {
        int postCount = config.getTestDataCount("post");
        List<Post> posts = new ArrayList<>();

        String[] contents = {
                "Hello world! This is my first post.",
                "Beautiful day today! 🌞",
                "Learning Jackson serialization is fun!",
                "JSON and YAML are great formats for data exchange.",
                "Programming in Java is awesome!"
        };

        for (int i = 0; i < postCount && i < contents.length && !users.isEmpty(); i++) {
            try {
                User author = users.get(ThreadLocalRandom.current().nextInt(users.size()));
                LocalDate postDate = LocalDate.now().minusDays(ThreadLocalRandom.current().nextInt(30));

                Post post = new Post(author, contents[i], postDate);
                posts.add(post);
                logger.debug("Created validated test post: {}", post);
            } catch (InvalidDataException e) {
                logger.warn("Failed to create test post {}: {}", i, e.getMessage());
            }
        }

        return posts;
    }

    // Existing methods remain the same but are now using validated data
    private static void demonstrateSerialization(PersistenceManager manager, List<User> users, List<Post> posts)
            throws DataSerializationException {

        logger.info("=== SERIALIZATION DEMO WITH VALIDATED DATA ===");

        // Serialization of users
        long startTime = System.currentTimeMillis();
        manager.save(users, "users", User.class, "JSON");
        long jsonTime = System.currentTimeMillis() - startTime;
        logger.info("JSON users serialization took {} ms", jsonTime);

        startTime = System.currentTimeMillis();
        manager.save(users, "users", User.class, "YAML");
        long yamlTime = System.currentTimeMillis() - startTime;
        logger.info("YAML users serialization took {} ms", yamlTime);

        // Serialization of posts
        startTime = System.currentTimeMillis();
        manager.saveAllFormats(posts, "posts", Post.class);
        long allFormatsTime = System.currentTimeMillis() - startTime;
        logger.info("All formats posts serialization took {} ms", allFormatsTime);

        logger.info("========================================");
    }

    private static void demonstrateDeserialization(PersistenceManager manager, List<User> originalUsers, List<Post> originalPosts)
            throws DataSerializationException {

        logger.info("=== DESERIALIZATION DEMO ===");

        // Deserialization of users
        long startTime = System.currentTimeMillis();
        List<User> jsonUsers = manager.load("users", User.class, "JSON");
        long jsonTime = System.currentTimeMillis() - startTime;
        logger.info("JSON users deserialization took {} ms, loaded {} users", jsonTime, jsonUsers.size());

        startTime = System.currentTimeMillis();
        List<User> yamlUsers = manager.load("users", User.class, "YAML");
        long yamlTime = System.currentTimeMillis() - startTime;
        logger.info("YAML users deserialization took {} ms, loaded {} users", yamlTime, yamlUsers.size());

        // Deserialization of posts
        List<Post> jsonPosts = manager.load("posts", Post.class, "JSON");
        List<Post> yamlPosts = manager.load("posts", Post.class, "YAML");

        // Data integrity comparison
        compareData(originalUsers, jsonUsers, "Users JSON");
        compareData(originalUsers, yamlUsers, "Users YAML");
        compareData(jsonUsers, yamlUsers, "Users JSON vs YAML");

        compareData(originalPosts, jsonPosts, "Posts JSON");
        compareData(originalPosts, yamlPosts, "Posts YAML");
        compareData(jsonPosts, yamlPosts, "Posts JSON vs YAML");

        logger.info("===========================");
    }

    private static <T> void compareData(List<T> list1, List<T> list2, String comparison) {
        logger.info("Comparing {}: {}", comparison,
                list1.equals(list2) ? "IDENTICAL" : "DIFFERENT");

        if (list1.size() != list2.size()) {
            logger.warn("Size mismatch in {}: {} vs {}", comparison, list1.size(), list2.size());
            return;
        }

        for (int i = 0; i < list1.size(); i++) {
            T item1 = list1.get(i);
            T item2 = list2.get(i);

            if (!item1.equals(item2)) {
                logger.warn("Item mismatch at index {} in {}: {} vs {}",
                        i, comparison, item1, item2);
            }
        }
    }

    private static void demonstrateErrorHandling(PersistenceManager manager) {
        logger.info("=== ERROR HANDLING DEMO ===");

        // Test with null list
        try {
            manager.save(null, "users", User.class, "JSON");
        } catch (DataSerializationException e) {
            logger.info("Correctly handled null list: {}", e.getMessage());
        }

        // Test with empty entity type
        try {
            manager.save(List.of(), "", User.class, "JSON");
        } catch (DataSerializationException e) {
            logger.info("Correctly handled empty entity type: {}", e.getMessage());
        }

        // Test with unsupported format
        try {
            manager.save(List.of(), "users", User.class, "XML");
        } catch (DataSerializationException e) {
            logger.info("Correctly handled unsupported format: {}", e.getMessage());
        }

        // Test loading from non-existent file
        try {
            List<User> users = manager.load("nonexistent", User.class, "JSON");
            logger.info("Loading from non-existent file returned {} users", users.size());
        } catch (DataSerializationException e) {
            logger.info("Loading from non-existent file: {}", e.getMessage());
        }

        // Show supported formats
        String[] supportedFormats = manager.getSupportedFormats();
        logger.info("Supported formats: {}", String.join(", ", supportedFormats));

        logger.info("==========================");
    }
}