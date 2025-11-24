package service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import ua.model.*;
import ua.repository.*;
import ua.service.FileReaderService;
import ua.service.ParallelFileLoaderService;
import ua.util.PerformanceLogger;
import ua.exceptions.InvalidDataException;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ParallelFileLoaderService
 */
@DisplayName("ParallelFileLoaderService Tests")
public class ParallelFileLoaderServiceTest {

    private ParallelFileLoaderService loaderService;
    private FileReaderService fileReaderService;
    private PerformanceLogger performanceLogger;

    @BeforeEach
    public void setUp() {
        fileReaderService = new FileReaderService();
        performanceLogger = new PerformanceLogger();
        loaderService = new ParallelFileLoaderService(fileReaderService, performanceLogger);
    }

    @Test
    @DisplayName("Test Parallel Stream Loading")
    public void testParallelStreamLoading() throws Exception {
        // Create test repositories
        UserRepository userRepository = new UserRepository();
        PostRepository postRepository = new PostRepository();
        CommentRepository commentRepository = new CommentRepository();
        MessageRepository messageRepository = new MessageRepository();
        FriendRequestRepository friendRequestRepository = new FriendRequestRepository();

        // Create test file
        String testFile = "test_users.txt";
        createTestUserFile(testFile);

        try {
            // Load data
            List<User> users = fileReaderService.readUsersFromFile(testFile);
            users.parallelStream().forEach(userRepository::add);

            // Assertions
            assertFalse(userRepository.isEmpty(), "Repository should not be empty");
            assertTrue(userRepository.size() > 0, "Users should be loaded");
            assertEquals(users.size(), userRepository.size(), "All users should be added");

            System.out.println("✓ Test passed: Parallel stream loading works");
        } catch (InvalidDataException e) {
            fail("Test failed with InvalidDataException: " + e.getMessage());
        } finally {
            Files.deleteIfExists(Paths.get(testFile));
        }
    }

    @Test
    @DisplayName("Test Thread Safety of Repositories")
    public void testThreadSafetyOfRepositories() throws InterruptedException {
        UserRepository userRepository = new UserRepository();
        AtomicInteger successCount = new AtomicInteger(0);
        int threadCount = 10;
        int usersPerThread = 100;
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int t = 0; t < threadCount; t++) {
            final int threadId = t;
            new Thread(() -> {
                try {
                    for (int i = 0; i < usersPerThread; i++) {
                        try {
                            User user = new User(
                                    "User_" + threadId + "_" + i,
                                    "user" + threadId + "_" + i + "@test.com",
                                    LocalDate.now()
                            );
                            if (userRepository.add(user)) {
                                successCount.incrementAndGet();
                            }
                        } catch (InvalidDataException e) {
                            System.err.println("Error creating user: " + e.getMessage());
                        }
                    }
                } finally {
                    latch.countDown();
                }
            }).start();
        }

        latch.await();

        assertEquals(threadCount * usersPerThread, userRepository.size(),
                "All users should be added thread-safely");
        System.out.println("✓ Test passed: Thread-safe addition works. Added: " + userRepository.size());
    }

    @Test
    @DisplayName("Test Concurrent HashMap Usage")
    public void testConcurrentHashMapUsage() throws InterruptedException {
        var concurrentMap = new ConcurrentHashMap<String, List<String>>();

        // Simulate concurrent access
        var threads = new Thread[5];
        for (int i = 0; i < 5; i++) {
            final int threadId = i;
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 100; j++) {
                    String key = "key_" + threadId;
                    concurrentMap.putIfAbsent(key, new java.util.ArrayList<>());
                    concurrentMap.get(key).add("value_" + j);
                }
            });
            threads[i].start();
        }

        for (Thread t : threads) {
            t.join();
        }

        assertFalse(concurrentMap.isEmpty(), "Map should not be empty");
        assertEquals(5, concurrentMap.size(), "Should have 5 entries");
        System.out.println("✓ Test passed: ConcurrentHashMap thread-safety works. Size: " + concurrentMap.size());
    }

    @Test
    @DisplayName("Test User Repository Add Operation")
    public void testUserRepositoryAddOperation() throws InvalidDataException {
        UserRepository userRepository = new UserRepository();

        User user1 = new User("Alice", "alice@test.com", LocalDate.now());
        User user2 = new User("Bob", "bob@test.com", LocalDate.now());
        User user3 = new User("Charlie", "charlie@test.com", LocalDate.now());

        assertTrue(userRepository.add(user1), "First user should be added");
        assertTrue(userRepository.add(user2), "Second user should be added");
        assertTrue(userRepository.add(user3), "Third user should be added");

        assertEquals(3, userRepository.size(), "Repository should have 3 users");

        System.out.println("✓ Test passed: User repository operations work correctly");
    }

    private void createTestUserFile(String filePath) throws Exception {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("John Doe;john@gmail.com;2023-01-15\n");
            writer.write("Jane Smith;jane@yahoo.com;2023-02-20\n");
            writer.write("Bob Johnson;bob@gmail.com;2023-03-10\n");
        }
    }
}