package ua;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.config.AppConfig;
import ua.model.User;
import ua.model.Post;
import ua.model.Comment;
import ua.model.FriendRequest;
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
        logger.info("Starting Jackson Serialization Demo Application");

        // === ДЕМОНСТРАЦІЯ ІСНУЮЧОЇ ФУНКЦІОНАЛЬНОСТІ ===
        demonstrateExistingFunctionality();

        // === ДЕМОНСТРАЦІЯ JACKSON СЕРІАЛІЗАЦІЇ ===
        try {
            AppConfig config = new AppConfig();
            config.logConfiguration();

            PersistenceManager persistenceManager = new PersistenceManager(config);
            logger.info("Persistence manager initialized");

            // Створення тестових даних
            List<User> users = createTestUsers(config);
            List<Post> posts = createTestPosts(users, config);

            // Демонстрація серіалізації
            demonstrateSerialization(persistenceManager, users, posts);

            // Демонстрація десеріалізації
            demonstrateDeserialization(persistenceManager, users, posts);

            // Демонстрація обробки помилок
            demonstrateErrorHandling(persistenceManager);

            logger.info("Jackson serialization demo completed successfully");

        } catch (Exception e) {
            logger.error("Jackson serialization demo failed: {}", e.getMessage(), e);
        }
    }

    private static void demonstrateExistingFunctionality() {
        System.out.println("\n=== ДЕМОНСТРАЦІЯ ІСНУЮЧОЇ ФУНКЦІОНАЛЬНОСТІ ===");

        // --- USERS ---
        User user1 = new User("Ivan", "ivan@example.com", LocalDate.of(2025, 9, 16));
        User user2 = new User("Anna", "anna@example.com", LocalDate.of(2025, 9, 16));

        System.out.println("Users:");
        System.out.println(user1);
        System.out.println(user2);

        // --- POSTS ---
        Post post1 = new Post(user1, "Hello world!", LocalDate.of(2025, 9, 16));
        Post post2 = new Post(user2, "This is my first post", LocalDate.of(2025, 9, 16));

        System.out.println("\nPosts:");
        System.out.println(post1);
        System.out.println(post2);

        // --- POST UTILS ---
        String formattedName = PostUtils.formatName("  ivan  ");
        System.out.println("\nFormatted name: " + formattedName);

        // Перевірка сеттера з помилкою
        try {
            post1.setContent("");  // invalid
        } catch (IllegalArgumentException e) {
            System.out.println("Caught exception for invalid post content: " + e.getMessage());
        }

        // equals & hashCode
        Post anotherPost = new Post(user1, "Hello world!", LocalDate.of(2025, 9, 16));
        System.out.println("\npost1 equals anotherPost? " + post1.equals(anotherPost));

        // --- COMMENTS ---
        Comment comment1 = new Comment("Post1", user2, "Nice post!", LocalDate.now());
        Comment comment2 = new Comment("Post1", user1, "Thanks!", LocalDate.now().minusDays(10));

        System.out.println("\nComments:");
        System.out.println(comment1);
        System.out.println(comment2);

        // --- COMMENT UTILS ---
        System.out.println("\nComment1 is recent? " + CommentUtils.isRecent(comment1.commentDate()));
        System.out.println("Comment2 is recent? " + CommentUtils.isRecent(comment2.commentDate()));
        System.out.println("Formatted comment1: " + CommentUtils.format(comment1));

        // --- FRIEND REQUESTS ---
        FriendRequest request = new FriendRequest(user1, user2, LocalDate.now(), "Let's be friends!");

        System.out.println("\nFriendRequest:");
        System.out.println(request);

        // --- FRIEND REQUEST UTILS ---
        System.out.println("\nFriendRequest is active? " + FriendRequestUtils.isActive(request));
        System.out.println("FriendRequest not self? " + FriendRequestUtils.isNotSelfRequest(user1, user2));
        System.out.println("Formatted request: " + FriendRequestUtils.format(request));

        // Демонстрація enum
        FriendRequest.FriendRequestStatus requestStatus = FriendRequest.FriendRequestStatus.PENDING;
        switch (requestStatus) {
            case PENDING -> System.out.println("The friend request is pending.");
            case ACCEPTED -> System.out.println("The friend request has been accepted.");
            case DECLINED -> System.out.println("The friend request has been declined.");
            case CANCELED -> System.out.println("The friend request was canceled.");
        }

        // Switch expression
        FriendRequest.FriendRequestStatus requestStatus1 = FriendRequest.FriendRequestStatus.CANCELED;
        String message = switch (requestStatus1) {
            case PENDING -> "Pending request...";
            case ACCEPTED -> "Accepted request!";
            case DECLINED -> "Declined request!";
            case CANCELED -> "Canceled request.";
        };
        System.out.println("Switch expression message: " + message);

        // Перевірка помилкових даних
        try {
            new FriendRequest(user1, user1, LocalDate.now(), "Self request");
        } catch (IllegalArgumentException e) {
            System.out.println("Caught exception for invalid FriendRequest: " + e.getMessage());
        }

        // File reading service
        FileReaderService fileReaderService = new FileReaderService();
        try {
            String path = Main.class.getClassLoader().getResource("user.txt").getPath();
            List<User> users = fileReaderService.readUsersFromFile(path);
            System.out.println("Users from file:");
            for (User user : users) {
                System.out.println(user);
            }
        } catch (InvalidDataException e) {
            System.out.println("Error reading users: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("File not found or other error: " + e.getMessage());
        }
    }

    private static List<User> createTestUsers(AppConfig config) {
        int userCount = config.getTestDataCount("user");
        List<User> users = new ArrayList<>();

        String[] usernames = {"alice", "bob", "charlie", "diana", "eve", "frank", "grace"};
        String[] domains = {"example.com", "test.org", "demo.net", "sample.edu"};

        for (int i = 0; i < userCount; i++) {
            String username = usernames[i % usernames.length] + (i > usernames.length - 1 ? i : "");
            String domain = domains[ThreadLocalRandom.current().nextInt(domains.length)];
            String email = username + "@" + domain;

            LocalDate registrationDate = LocalDate.now()
                    .minusDays(ThreadLocalRandom.current().nextInt(365));

            User user = new User(username, email, registrationDate);
            users.add(user);
            logger.debug("Created test user: {}", user);
        }

        return users;
    }

    private static List<Post> createTestPosts(List<User> users, AppConfig config) {
        int postCount = config.getTestDataCount("post");
        List<Post> posts = new ArrayList<>();

        String[] contents = {
                "Hello world! This is my first post.",
                "Beautiful day today! 🌞",
                "Learning Jackson serialization is fun!",
                "JSON and YAML are great formats for data exchange.",
                "Programming in Java is awesome!"
        };

        for (int i = 0; i < postCount && i < contents.length; i++) {
            User author = users.get(ThreadLocalRandom.current().nextInt(users.size()));
            LocalDate postDate = LocalDate.now().minusDays(ThreadLocalRandom.current().nextInt(30));

            Post post = new Post(author, contents[i], postDate);
            posts.add(post);
            logger.debug("Created test post: {}", post);
        }

        return posts;
    }

    private static void demonstrateSerialization(PersistenceManager manager, List<User> users, List<Post> posts)
            throws DataSerializationException {

        logger.info("=== SERIALIZATION DEMO ===");

        // Серіалізація користувачів
        long startTime = System.currentTimeMillis();
        manager.save(users, "users", User.class, "JSON");
        long jsonTime = System.currentTimeMillis() - startTime;
        logger.info("JSON users serialization took {} ms", jsonTime);

        startTime = System.currentTimeMillis();
        manager.save(users, "users", User.class, "YAML");
        long yamlTime = System.currentTimeMillis() - startTime;
        logger.info("YAML users serialization took {} ms", yamlTime);

        // Серіалізація постів
        startTime = System.currentTimeMillis();
        manager.saveAllFormats(posts, "posts", Post.class);
        long allFormatsTime = System.currentTimeMillis() - startTime;
        logger.info("All formats posts serialization took {} ms", allFormatsTime);

        logger.info("========================");
    }

    private static void demonstrateDeserialization(PersistenceManager manager, List<User> originalUsers, List<Post> originalPosts)
            throws DataSerializationException {

        logger.info("=== DESERIALIZATION DEMO ===");

        // Десеріалізація користувачів
        long startTime = System.currentTimeMillis();
        List<User> jsonUsers = manager.load("users", User.class, "JSON");
        long jsonTime = System.currentTimeMillis() - startTime;
        logger.info("JSON users deserialization took {} ms, loaded {} users", jsonTime, jsonUsers.size());

        startTime = System.currentTimeMillis();
        List<User> yamlUsers = manager.load("users", User.class, "YAML");
        long yamlTime = System.currentTimeMillis() - startTime;
        logger.info("YAML users deserialization took {} ms, loaded {} users", yamlTime, yamlUsers.size());

        // Десеріалізація постів
        List<Post> jsonPosts = manager.load("posts", Post.class, "JSON");
        List<Post> yamlPosts = manager.load("posts", Post.class, "YAML");

        // Порівняння цілісності даних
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

        // Тест з null списком
        try {
            manager.save(null, "users", User.class, "JSON");
        } catch (DataSerializationException e) {
            logger.info("Correctly handled null list: {}", e.getMessage());
        }

        // Тест з пустим типом сутності
        try {
            manager.save(List.of(), "", User.class, "JSON");
        } catch (DataSerializationException e) {
            logger.info("Correctly handled empty entity type: {}", e.getMessage());
        }

        // Тест з непідтримуваним форматом
        try {
            manager.save(List.of(), "users", User.class, "XML");
        } catch (DataSerializationException e) {
            logger.info("Correctly handled unsupported format: {}", e.getMessage());
        }

        // Тест завантаження з неіснуючого файлу
        try {
            List<User> users = manager.load("nonexistent", User.class, "JSON");
            logger.info("Loading from non-existent file returned {} users", users.size());
        } catch (DataSerializationException e) {
            logger.info("Loading from non-existent file: {}", e.getMessage());
        }

        // Показати підтримувані формати
        String[] supportedFormats = manager.getSupportedFormats();
        logger.info("Supported formats: {}", String.join(", ", supportedFormats));

        logger.info("==========================");
    }
}