package repository;

import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ua.model.Post;
import ua.model.User;
import ua.repository.PostRepository;

import java.time.LocalDate;
import java.util.List;

@DisplayName("PostRepository Sorting, Search and Immutability Tests")
class PostRepositoryTest {

    private PostRepository postRepository;
    private User alice;
    private User bob;
    private Post post1;
    private Post post2;
    private Post post3;

    @BeforeEach
    void setUp() {
        alice = new User("alice", "alice@example.com", LocalDate.of(2023, 1, 10));
        bob = new User("bob", "bob@example.com", LocalDate.of(2023, 1, 5));

        postRepository = new PostRepository();

        post1 = new Post(alice, "Hello World", LocalDate.of(2023, 2, 1));
        post2 = new Post(bob, "Second post", LocalDate.of(2023, 1, 20));
        post3 = new Post(alice, "Another post", LocalDate.of(2023, 1, 15));

        postRepository.add(post1);
        postRepository.add(post2);
        postRepository.add(post3);
    }

    // ===================== Sorting Tests =====================
    @Test
    @DisplayName("sortByDateAsc should sort posts by date ascending")
    void testSortByDateAsc() {
        List<Post> sorted = postRepository.sortByDateAsc();
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(sorted.get(0)).isEqualTo(post3);
        softly.assertThat(sorted.get(1)).isEqualTo(post2);
        softly.assertThat(sorted.get(2)).isEqualTo(post1);
        softly.assertAll();
    }

    @Test
    @DisplayName("sortByDateDesc should sort posts by date descending")
    void testSortByDateDesc() {
        List<Post> sorted = postRepository.sortByDateDesc();
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(sorted.get(0)).isEqualTo(post1);
        softly.assertThat(sorted.get(1)).isEqualTo(post2);
        softly.assertThat(sorted.get(2)).isEqualTo(post3);
        softly.assertAll();
    }

    @Test
    @DisplayName("sortByUserThenDate should sort posts by user then date")
    void testSortByUserThenDate() {
        List<Post> sorted = postRepository.sortByUserThenDate();
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(sorted.get(0)).isEqualTo(post3);
        softly.assertThat(sorted.get(1)).isEqualTo(post1);
        softly.assertThat(sorted.get(2)).isEqualTo(post2);
        softly.assertAll();
    }

    // ===================== Add/Null Tests =====================
    @Test
    @DisplayName("Adding null post should fail")
    void testAddNullPost() {
        boolean added = postRepository.add(null);
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(added).isFalse();
        softly.assertAll();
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
    }

    // ===================== Search Tests =====================
    @Test
    @DisplayName("Find posts by user")
    void testFindByUser() {
        List<Post> alicePosts = postRepository.findByUser(alice);
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(alicePosts).containsExactly(post1, post3);
        softly.assertAll();
    }

    @Test
    @DisplayName("Find posts by date range")
    void testFindByDateRange() {
        List<Post> posts = postRepository.findByDateRange(LocalDate.of(2023, 1, 16), LocalDate.of(2023, 2, 1));
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(posts).containsExactly(post1, post2);
        softly.assertAll();
    }

    @Test
    @DisplayName("Find posts by content keyword")
    void testFindByContentKeyword() {
        List<Post> posts = postRepository.findByContentKeyword("Hello");
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(posts).containsExactly(post1);
        softly.assertAll();
    }
}
