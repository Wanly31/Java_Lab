package service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.model.Post;
import ua.model.User;
import ua.repository.PostRepository;
import ua.repository.UserRepository;
import ua.service.DataProcessingService;
import ua.util.PerformanceLogger;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DataProcessingService
 */
public class DataProcessingServiceTest {

    private DataProcessingService processingService;
    private UserRepository userRepository;
    private PostRepository postRepository;
    private PerformanceLogger performanceLogger;

    @BeforeEach
    public void setUp() {
        performanceLogger = new PerformanceLogger();
        processingService = new DataProcessingService(4, performanceLogger);
        userRepository = new UserRepository();
        postRepository = new PostRepository();
        setupTestData();
    }

    @Test
    public void testFilterUsersByDomain() {
        List<User> gmailUsers = processingService.filterUsersByDomainAsync(userRepository, "gmail.com");

        assertNotNull(gmailUsers, "Result should not be null");
        assertTrue(gmailUsers.size() > 0, "Should find gmail users");
        gmailUsers.forEach(u -> assertTrue(u.getEmail().endsWith("@gmail.com")));

        System.out.println("✓ Test passed: Filter by domain works. Found: " + gmailUsers.size());
    }

    @Test
    public void testCountPostsByUser() {
        Map<User, Long> counts = processingService.countPostsByUserAsync(postRepository);

        assertNotNull(counts, "Result should not be null");
        assertFalse(counts.isEmpty(), "Should have post counts");

        long totalPosts = counts.values().stream().mapToLong(Long::longValue).sum();
        assertEquals(postRepository.size(), totalPosts, "Total posts should match");

        System.out.println("✓ Test passed: Count posts works. Users: " + counts.size());
    }

    @Test
    public void testFindPostsByKeyword() {
        List<Post> results = processingService.findPostsByKeywordAsync(postRepository, "test");

        assertNotNull(results, "Result should not be null");
        results.forEach(p -> assertTrue(p.getContent().toLowerCase().contains("test")));

        System.out.println("✓ Test passed: Find by keyword works. Found: " + results.size());
    }

    private void setupTestData() {
        try {
            // Create test users
            User user1 = new User("Alice", "alice@gmail.com", LocalDate.now());
            User user2 = new User("Bob", "bob@yahoo.com", LocalDate.now());
            User user3 = new User("Charlie", "charlie@gmail.com", LocalDate.now());

            userRepository.add(user1);
            userRepository.add(user2);
            userRepository.add(user3);

            // Create test posts
            Post post1 = new Post(user1, "This is a test post about Java", LocalDate.now());
            Post post2 = new Post(user1, "Another test with streams", LocalDate.now());
            Post post3 = new Post(user2, "Testing concurrent operations", LocalDate.now());
            Post post4 = new Post(user3, "Regular post without keyword", LocalDate.now());

            postRepository.add(post1);
            postRepository.add(post2);
            postRepository.add(post3);
            postRepository.add(post4);

        } catch (Exception e) {
            fail("Setup failed: " + e.getMessage());
        }
    }
}