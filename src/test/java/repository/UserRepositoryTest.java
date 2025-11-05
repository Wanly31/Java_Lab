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
import java.util.Map;

@DisplayName("UserRepository Sorting and Immutability Tests")
class UserRepositoryTest {

    private static final Logger logger = LoggerFactory.getLogger(UserRepositoryTest.class);

    private UserRepository userRepository;
    private User alice;
    private User bob;
    private User charlie;

    @BeforeEach
    void setUp() {
        logger.info("Setting up test data");

        userRepository = new UserRepository();

        // Створюємо користувачів тільки з валідними даними
        alice = new User("alice", "alice@gmail.com", LocalDate.of(2023, 1, 10));
        bob = new User("bob", "bob@yahoo.com", LocalDate.of(2022, 5, 15));
        charlie = new User("charlie", "charlie@gmail.com", LocalDate.of(2023, 3, 20));

        userRepository.add(alice);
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
        softly.assertThat(sorted).containsExactly(alice, bob, charlie);
        softly.assertAll();

        logger.info("sortByUsername test completed");
    }

    @Test
    @DisplayName("sortByEmail should sort users alphabetically by email")
    void testSortByEmail() {
        logger.info("Testing sortByEmail");
        List<User> sorted = userRepository.sortByEmail();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(sorted).containsExactly(alice, bob, charlie);
        softly.assertAll();

        logger.info("sortByEmail test completed");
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

    @Test
    @DisplayName("findByUsername should find users by partial username")
    void testFindByUsername() {
        List<User> results = userRepository.findByUsername("ali");

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(results).containsExactly(alice);
        softly.assertAll();
    }

    @Test
    @DisplayName("findByUsername with empty or null should return empty list")
    void testFindByUsernameEmptyOrNull() {
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(userRepository.findByUsername("")).isEmpty();
        softly.assertThat(userRepository.findByUsername(null)).isEmpty();
        softly.assertAll();
    }

    @Test
    @DisplayName("findByEmailDomain should find users by domain")
    void testFindByEmailDomain() {
        List<User> gmailUsers = userRepository.findByEmailDomain("gmail.com");

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(gmailUsers).containsExactlyInAnyOrder(alice, charlie);
        softly.assertAll();
    }

    @Test
    @DisplayName("findByEmailDomain with empty or null should return empty list")
    void testFindByEmailDomainEmptyOrNull() {
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(userRepository.findByEmailDomain("")).isEmpty();
        softly.assertThat(userRepository.findByEmailDomain(null)).isEmpty();
        softly.assertAll();
    }

    @Test
    @DisplayName("findByRegistrationDateRange should find users within range")
    void testFindByRegistrationDateRange() {
        List<User> results = userRepository.findByRegistrationDateRange(
                LocalDate.of(2022, 1, 1),
                LocalDate.of(2023, 1, 10)
        );

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(results).containsExactlyInAnyOrder(alice, bob);
        softly.assertAll();
    }

    @Test
    @DisplayName("findByRegistrationDateRange with invalid range should return empty list")
    void testFindByRegistrationDateRangeInvalid() {
        List<User> results = userRepository.findByRegistrationDateRange(
                LocalDate.of(2023, 1, 10),
                LocalDate.of(2022, 1, 1)
        );

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(results).isEmpty();
        softly.assertAll();
    }

    @Test
    @DisplayName("groupByEmailDomain should group users correctly")
    void testGroupByEmailDomain() {
        Map<String, List<User>> grouped = userRepository.groupByEmailDomain();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(grouped).hasSize(2);
        softly.assertThat(grouped.get("gmail.com")).containsExactlyInAnyOrder(alice, charlie);
        softly.assertThat(grouped.get("yahoo.com")).containsExactly(bob);
        softly.assertAll();
    }

    @Test
    @DisplayName("countByEmailDomain should count users correctly")
    void testCountByEmailDomain() {
        Map<String, Long> counts = userRepository.countByEmailDomain();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(counts.get("gmail.com")).isEqualTo(2L);
        softly.assertThat(counts.get("yahoo.com")).isEqualTo(1L);
        softly.assertAll();
    }

    @Test
    @DisplayName("getTotalUsers should return total number of users")
    void testGetTotalUsers() {
        long total = userRepository.getTotalUsers();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(total).isEqualTo(3L);
        softly.assertAll();
    }

}
