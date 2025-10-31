package repository;

import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.model.User;
import ua.repository.UserRepository;

import java.time.LocalDate;
import java.util.List;

@DisplayName("UserRepository Sorting and Immutability Tests")
class UserRepositoryTest {

    private static final Logger logger = LoggerFactory.getLogger(UserRepositoryTest.class);

    private UserRepository userRepository;
    private User alice;
    private User alice2;
    private User bob;
    private User charlie;

    @BeforeEach
    void setUp() {
        logger.info("Setting up test data");

        userRepository = new UserRepository();

        // Створюємо користувачів тільки з валідними даними
        alice = new User("alice", "alice@example.com", LocalDate.of(2023, 1, 10));
        alice2 = new User("alice", "alice2@example.com", LocalDate.of(2023, 1, 3));
        bob = new User("bob", "bob@example.com", LocalDate.of(2023, 1, 5));
        charlie = new User("charlie", "charlie@example.com", LocalDate.of(2023, 1, 7));

        userRepository.add(alice);
        userRepository.add(alice2);
        userRepository.add(bob);
        userRepository.add(charlie);

        logger.info("Test setup completed with {} users", userRepository.size());
    }

    @Test
    @DisplayName("sortByUsername should sort users alphabetically by username")
    void testSortByUsername() {
        logger.info("Testing sortByUsername");
        List<User> sorted = userRepository.sortByUsername();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(sorted).containsExactly(alice, alice2, bob, charlie);
        softly.assertAll();

        logger.info("sortByUsername test completed");
    }

    @Test
    @DisplayName("sortByEmail should sort users alphabetically by email")
    void testSortByEmail() {
        logger.info("Testing sortByEmail");
        List<User> sorted = userRepository.sortByEmail();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(sorted).containsExactly(alice2, alice, bob, charlie);
        softly.assertAll();

        logger.info("sortByEmail test completed");
    }

    @Test
    @DisplayName("sortByRegistrationDate should sort users by registration date ascending")
    void testSortByRegistrationDate() {
        logger.info("Testing sortByRegistrationDate");
        List<User> sorted = userRepository.sortByRegistrationDate();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(sorted).containsExactly(alice2, bob, charlie, alice);
        softly.assertAll();

        logger.info("sortByRegistrationDate test completed");
    }

    @Test
    @DisplayName("sortByRegistrationDateDesc should sort users by registration date descending")
    void testSortByRegistrationDateDesc() {
        logger.info("Testing sortByRegistrationDateDesc");
        List<User> sorted = userRepository.sortByRegistrationDateDesc();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(sorted).containsExactly(alice, charlie, bob, alice2);
        softly.assertAll();

        logger.info("sortByRegistrationDateDesc test completed");
    }

    @Test
    @DisplayName("Sorting should not modify the original repository")
    void testSortingDoesNotModifyRepository() {
        logger.info("Testing repository immutability on sorting");

        List<User> original = userRepository.getAll();
        userRepository.sortByUsername();
        userRepository.sortByEmail();
        userRepository.sortByRegistrationDate();
        userRepository.sortByRegistrationDateDesc();
        List<User> current = userRepository.getAll();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(current).isEqualTo(original);
        softly.assertAll();

        logger.info("Repository immutability test completed");
    }

    @Test
    @DisplayName("Sorting empty repository should return empty list")
    void testSortingEmptyRepository() {
        logger.info("Testing sorting on empty repository");
        UserRepository emptyRepo = new UserRepository();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(emptyRepo.sortByUsername()).isEmpty();
        softly.assertThat(emptyRepo.sortByEmail()).isEmpty();
        softly.assertThat(emptyRepo.sortByRegistrationDate()).isEmpty();
        softly.assertThat(emptyRepo.sortByRegistrationDateDesc()).isEmpty();
        softly.assertAll();

        logger.info("Empty repository sorting test completed");
    }

    @Test
    @DisplayName("Sorting single user should return list with that user")
    void testSortingSingleUser() {
        logger.info("Testing sorting with single user");
        UserRepository singleRepo = new UserRepository();
        User single = new User("dave", "dave@example.com", LocalDate.of(2023, 1, 1));
        singleRepo.add(single);

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(singleRepo.sortByUsername()).containsExactly(single);
        softly.assertThat(singleRepo.sortByEmail()).containsExactly(single);
        softly.assertThat(singleRepo.sortByRegistrationDate()).containsExactly(single);
        softly.assertThat(singleRepo.sortByRegistrationDateDesc()).containsExactly(single);
        softly.assertAll();

        logger.info("Single user sorting test completed");
    }
}
