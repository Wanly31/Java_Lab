package repository;

import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.exceptions.InvalidDataException;
import ua.model.Post;
import ua.model.User;
import ua.repository.PostRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

@DisplayName("PostRepository Sorting, Search, Validation and Immutability Tests")
class PostRepositoryTest {

    private static final Logger logger = LoggerFactory.getLogger(PostRepositoryTest.class);

    private PostRepository postRepository;
    private User alice;
    private User bob;
    private User charlie;
    private Post post1;
    private Post post2;
    private Post post3;
    private Post post4;

    @BeforeEach
    void setUp() throws InvalidDataException {
        logger.info("Setting up PostRepositoryTest");

        try {
            // Create valid test users
            alice = new User("alice", "alice@example.com", LocalDate.of(2023, 1, 10));
            bob = new User("bob", "bob@example.com", LocalDate.of(2023, 1, 5));
            charlie = new User("charlie", "charlie@test.org", LocalDate.of(2023, 2, 15));

            postRepository = new PostRepository();

            // Create valid test posts
            post1 = new Post(alice, "Hello World", LocalDate.of(2023, 2, 1));
            post2 = new Post(bob, "Second post", LocalDate.of(2023, 1, 20));
            post3 = new Post(alice, "Another post", LocalDate.of(2023, 1, 15));
            post4 = new Post(charlie, "Charlie's thoughts on programming", LocalDate.of(2023, 2, 10));

            // Add posts to repository
            postRepository.add(post1);
            postRepository.add(post2);
            postRepository.add(post3);
            postRepository.add(post4);

            logger.info("Successfully set up test data with {} posts", postRepository.size());
        } catch (InvalidDataException e) {
            logger.error("Failed to set up test data: {}", e.getMessage());
            throw e;
        }
    }

    // ===================== Validation Tests =====================

    @Test
    @DisplayName("Should successfully add valid post with validation")
    void testAddValidPostWithValidation() throws InvalidDataException {
        // Given: a valid new post
        User newUser = new User("diana", "diana@example.com", LocalDate.of(2023, 3, 1));
        Post validPost = new Post(newUser, "Diana's first post!", LocalDate.of(2023, 3, 5));
        int initialSize = postRepository.size();

        // When: adding with validation
        boolean added = postRepository.addWithValidation(validPost);

        // Then: should succeed
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(added).isTrue();
        softly.assertThat(postRepository.size()).isEqualTo(initialSize + 1);
        softly.assertThat(postRepository.contains(validPost)).isTrue();
        softly.assertAll();

        logger.info("Successfully added valid post with validation");
    }

    @Test
    @DisplayName("Should reject null post with validation")
    void testAddNullPostWithValidation() {
        // When/Then: adding null post should throw exception
        assertThatThrownBy(() -> postRepository.addWithValidation(null))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("cannot be null");

        logger.info("Correctly rejected null post with validation");
    }

    @Test
    @DisplayName("Should demonstrate that invalid posts cannot be created")
    void testInvalidPostCreationPrevention() {
        logger.info("Testing that invalid posts cannot be created");

        // When/Then: attempting to create invalid posts should throw InvalidDataException
        assertThatThrownBy(() ->
                new Post(null, "", LocalDate.now().plusDays(10))
        )
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("author: cannot be null")
                .hasMessageContaining("content: cannot be empty")
                .hasMessageContaining("date: cannot be in the future");

        logger.info("Invalid post creation prevention test passed");
    }

    @Test
    @DisplayName("Should handle post setter validation")
    void testPostSetterValidation() throws InvalidDataException {
        // Given: a valid post
        User testUser = new User("setter_test", "setter@example.com", LocalDate.of(2023, 1, 1));
        Post testPost = new Post(testUser, "Original content", LocalDate.of(2023, 1, 5));

        // When/Then: valid setter should work
        assertThatCode(() -> testPost.setContent("Updated valid content")).doesNotThrowAnyException();
        assertThat(testPost.getContent()).isEqualTo("Updated valid content");

        // When/Then: invalid setter should throw exception
        assertThatThrownBy(() -> testPost.setContent(""))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("content: cannot be empty");

        logger.info("Post setter validation test passed");
    }

    // ===================== Sorting Tests =====================

    @Test
    @DisplayName("sortByDateAsc should sort posts by date ascending")
    void testSortByDateAsc() {
        List<Post> sorted = postRepository.sortByDateAsc();
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(sorted).hasSize(4);
        softly.assertThat(sorted.get(0)).isEqualTo(post3); // 2023-01-15
        softly.assertThat(sorted.get(1)).isEqualTo(post2); // 2023-01-20
        softly.assertThat(sorted.get(2)).isEqualTo(post1); // 2023-02-01
        softly.assertThat(sorted.get(3)).isEqualTo(post4); // 2023-02-10
        softly.assertAll();

        logger.info("Date ascending sort test passed");
    }

    @Test
    @DisplayName("sortByDateDesc should sort posts by date descending")
    void testSortByDateDesc() {
        List<Post> sorted = postRepository.sortByDateDesc();
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(sorted).hasSize(4);
        softly.assertThat(sorted.get(0)).isEqualTo(post4); // 2023-02-10
        softly.assertThat(sorted.get(1)).isEqualTo(post1); // 2023-02-01
        softly.assertThat(sorted.get(2)).isEqualTo(post2); // 2023-01-20
        softly.assertThat(sorted.get(3)).isEqualTo(post3); // 2023-01-15
        softly.assertAll();

        logger.info("Date descending sort test passed");
    }

    @Test
    @DisplayName("sortByUserThenDate should sort posts by user then date")
    void testSortByUserThenDate() {
        List<Post> sorted = postRepository.sortByUserThenDate();
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(sorted).hasSize(4);
        // Alice's posts first (alphabetically), then by date
        softly.assertThat(sorted.get(0)).isEqualTo(post3); // alice, 2023-01-15
        softly.assertThat(sorted.get(1)).isEqualTo(post1); // alice, 2023-02-01
        softly.assertThat(sorted.get(2)).isEqualTo(post2); // bob, 2023-01-20
        softly.assertThat(sorted.get(3)).isEqualTo(post4); // charlie, 2023-02-10
        softly.assertAll();

        logger.info("User then date sort test passed");
    }

    // ===================== Add/Null Tests =====================

    @Test
    @DisplayName("Adding null post should fail")
    void testAddNullPost() {
        boolean added = postRepository.add(null);
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(added).isFalse();
        softly.assertAll();

        logger.info("Null post rejection test passed");
    }

    // ===================== Immutability Tests =====================

    @Test
    @DisplayName("Repository immutability after sorting")
    void testSortingDoesNotModifyRepository() {
        List<Post> original = postRepository.getAll();
        postRepository.sortByDateAsc();
        postRepository.sortByDateDesc();
        postRepository.sortByUserThenDate();
        List<Post> current = postRepository.getAll();
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(current).isEqualTo(original);
        softly.assertAll();

        logger.info("Repository immutability test passed");
    }

    @Test
    @DisplayName("Returned lists should be independent from repository")
    void testReturnedListsAreIndependent() {
        List<Post> list1 = postRepository.getAll();
        List<Post> list2 = postRepository.getAll();

        // Modify one list
        list1.clear();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(list2).hasSize(4); // Should still have original data
        softly.assertThat(postRepository.getAll()).hasSize(4); // Repository should be unchanged
        softly.assertAll();

        logger.info("List independence test passed");
    }

    // ===================== Search Tests =====================

    @Test
    @DisplayName("Find posts by user")
    void testFindByUser() {
        List<Post> alicePosts = postRepository.findByUser(alice);
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(alicePosts).hasSize(2);
        softly.assertThat(alicePosts).containsExactlyInAnyOrder(post1, post3);
        softly.assertAll();

        logger.info("Find by user test passed");
    }

    @Test
    @DisplayName("Find posts by null user should return empty list")
    void testFindByNullUser() {
        List<Post> posts = postRepository.findByUser(null);
        assertThat(posts).isEmpty();

        logger.info("Find by null user test passed");
    }

    @Test
    @DisplayName("Find posts by date range")
    void testFindByDateRange() {
        List<Post> posts = postRepository.findByDateRange(LocalDate.of(2023, 1, 16), LocalDate.of(2023, 2, 1));
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(posts).hasSize(2);
        softly.assertThat(posts).containsExactlyInAnyOrder(post1, post2);
        softly.assertAll();

        logger.info("Find by date range test passed");
    }

    @Test
    @DisplayName("Find posts by invalid date range should return empty list")
    void testFindByInvalidDateRange() {
        List<Post> posts = postRepository.findByDateRange(LocalDate.of(2023, 2, 1), LocalDate.of(2023, 1, 1));
        assertThat(posts).isEmpty();

        logger.info("Find by invalid date range test passed");
    }

    @Test
    @DisplayName("Find posts by content keyword")
    void testFindByContentKeyword() {
        List<Post> posts = postRepository.findByContentKeyword("Hello");
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(posts).hasSize(1);
        softly.assertThat(posts).containsExactly(post1);
        softly.assertAll();

        logger.info("Find by content keyword test passed");
    }

    @Test
    @DisplayName("Find posts by content keyword case insensitive")
    void testFindByContentKeywordCaseInsensitive() {
        List<Post> posts = postRepository.findByContentKeyword("HELLO");
        assertThat(posts).hasSize(1);
        assertThat(posts).containsExactly(post1);

        logger.info("Case insensitive keyword search test passed");
    }

    @Test
    @DisplayName("Find posts by empty keyword should return empty list")
    void testFindByEmptyKeyword() {
        List<Post> posts = postRepository.findByContentKeyword("");
        assertThat(posts).isEmpty();

        logger.info("Empty keyword search test passed");
    }

    // ===================== Grouping Tests =====================

    @Test
    @DisplayName("Group posts by user")
    void testGroupByUser() {
        Map<User, List<Post>> grouped = postRepository.groupByUser();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(grouped).hasSize(3);
        softly.assertThat(grouped.get(alice)).hasSize(2);
        softly.assertThat(grouped.get(bob)).hasSize(1);
        softly.assertThat(grouped.get(charlie)).hasSize(1);
        softly.assertThat(grouped.get(alice)).containsExactlyInAnyOrder(post1, post3);
        softly.assertThat(grouped.get(bob)).containsExactly(post2);
        softly.assertThat(grouped.get(charlie)).containsExactly(post4);
        softly.assertAll();

        logger.info("Group by user test passed");
    }

    @Test
    @DisplayName("Group posts by date")
    void testGroupByDate() {
        Map<LocalDate, List<Post>> grouped = postRepository.groupByDate();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(grouped).hasSize(4); // Each post has different date
        softly.assertThat(grouped.get(LocalDate.of(2023, 2, 1))).containsExactly(post1);
        softly.assertThat(grouped.get(LocalDate.of(2023, 1, 20))).containsExactly(post2);
        softly.assertThat(grouped.get(LocalDate.of(2023, 1, 15))).containsExactly(post3);
        softly.assertThat(grouped.get(LocalDate.of(2023, 2, 10))).containsExactly(post4);
        softly.assertAll();

        logger.info("Group by date test passed");
    }

    // ===================== Counting Tests =====================

    @Test
    @DisplayName("Count posts by user")
    void testCountByUser() {
        Map<User, Long> counts = postRepository.countByUser();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(counts).hasSize(3);
        softly.assertThat(counts.get(alice)).isEqualTo(2L);
        softly.assertThat(counts.get(bob)).isEqualTo(1L);
        softly.assertThat(counts.get(charlie)).isEqualTo(1L);
        softly.assertAll();

        logger.info("Count by user test passed");
    }

    @Test
    @DisplayName("Get total posts count")
    void testGetTotalPosts() {
        long total = postRepository.getTotalPosts();
        assertThat(total).isEqualTo(4L);

        logger.info("Total posts count test passed");
    }

    // ===================== Edge Case Tests =====================

    @Test
    @DisplayName("Repository operations with empty repository")
    void testEmptyRepositoryOperations() throws InvalidDataException {
        PostRepository emptyRepo = new PostRepository();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(emptyRepo.sortByDateAsc()).isEmpty();
        softly.assertThat(emptyRepo.sortByDateDesc()).isEmpty();
        softly.assertThat(emptyRepo.sortByUserThenDate()).isEmpty();
        softly.assertThat(emptyRepo.findByUser(alice)).isEmpty();
        softly.assertThat(emptyRepo.findByDateRange(LocalDate.now(), LocalDate.now().plusDays(1))).isEmpty();
        softly.assertThat(emptyRepo.findByContentKeyword("test")).isEmpty();
        softly.assertThat(emptyRepo.groupByUser()).isEmpty();
        softly.assertThat(emptyRepo.groupByDate()).isEmpty();
        softly.assertThat(emptyRepo.countByUser()).isEmpty();
        softly.assertThat(emptyRepo.getTotalPosts()).isEqualTo(0L);
        softly.assertAll();

        logger.info("Empty repository operations test passed");
    }

    @Test
    @DisplayName("Repository operations with single post")
    void testSinglePostOperations() throws InvalidDataException {
        PostRepository singleRepo = new PostRepository();
        User singleUser = new User("single", "single@example.com", LocalDate.of(2023, 1, 1));
        Post singlePost = new Post(singleUser, "Only post", LocalDate.of(2023, 1, 1));
        singleRepo.add(singlePost);

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(singleRepo.sortByDateAsc()).containsExactly(singlePost);
        softly.assertThat(singleRepo.findByUser(singleUser)).containsExactly(singlePost);
        softly.assertThat(singleRepo.groupByUser()).hasSize(1);
        softly.assertThat(singleRepo.countByUser().get(singleUser)).isEqualTo(1L);
        softly.assertThat(singleRepo.getTotalPosts()).isEqualTo(1L);
        softly.assertAll();

        logger.info("Single post operations test passed");
    }

    // ===================== Complex Validation Scenarios =====================

    @Test
    @DisplayName("Should handle edge case valid data")
    void testEdgeCaseValidData() throws InvalidDataException {
        // Given: edge case but valid data
        User edgeUser = new User("A", "a@b.co", LocalDate.of(1900, 1, 1));
        Post edgePost = new Post(edgeUser, "X", LocalDate.of(1900, 1, 2));

        // When: adding to repository
        boolean added = postRepository.addWithValidation(edgePost);

        // Then: should succeed
        assertThat(added).isTrue();
        assertThat(postRepository.contains(edgePost)).isTrue();

        logger.info("Edge case valid data test passed");
    }

    @Test
    @DisplayName("Should preserve validation through repository operations")
    void testValidationPreservationThroughOperations() throws InvalidDataException {
        // Given: a valid post in repository
        User testUser = new User("validation_test", "validation@example.com", LocalDate.of(2023, 6, 1));
        Post testPost = new Post(testUser, "Validation test post", LocalDate.of(2023, 6, 5));
        postRepository.addWithValidation(testPost);

        // When: performing various repository operations
        List<Post> sorted = postRepository.sortByDateAsc();
        List<Post> filtered = postRepository.findByUser(testUser);
        Map<User, List<Post>> grouped = postRepository.groupByUser();

        // Then: all operations should return valid data
        assertThat(sorted).contains(testPost);
        assertThat(filtered).contains(testPost);
        assertThat(grouped.get(testUser)).contains(testPost);

        // Verify the post data integrity
        Post retrievedPost = filtered.get(0);
        assertThat(retrievedPost.getAuthor()).isEqualTo(testUser);
        assertThat(retrievedPost.getContent()).isEqualTo("Validation test post");
        assertThat(retrievedPost.getDate()).isEqualTo(LocalDate.of(2023, 6, 5));

        logger.info("Validation preservation test passed");
    }
}