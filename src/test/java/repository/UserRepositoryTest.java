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

@DisplayName("UserRepository Sorting and Filtering Tests")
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
    @DisplayName("sortByName should sort users alphabetically by name")
    void testSortByName() {
        logger.info("Testing sortByName");
        List<User> sorted = userRepository.sortByName();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(sorted).containsExactly(alice, bob, charlie);
        softly.assertAll();

        logger.info("sortByName test completed");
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
    @DisplayName("sortByRegistrationDate should sort users by registration date")
    void testSortByRegistrationDate() {
        logger.info("Testing sortByRegistrationDate");
        List<User> sorted = userRepository.sortByRegistrationDate();

        SoftAssertions softly = new SoftAssertions();
        // bob (2022-05-15), alice (2023-01-10), charlie (2023-03-20)
        softly.assertThat(sorted).containsExactly(bob, alice, charlie);
        softly.assertAll();

        logger.info("sortByRegistrationDate test completed");
    }

    @Test
    @DisplayName("sortByRegistrationDateThenName should sort by date then name")
    void testSortByRegistrationDateThenName() {
        logger.info("Testing sortByRegistrationDateThenName");
        List<User> sorted = userRepository.sortByRegistrationDateThenName();

        SoftAssertions softly = new SoftAssertions();
        // bob (2022-05-15), alice (2023-01-10), charlie (2023-03-20)
        softly.assertThat(sorted).containsExactly(bob, alice, charlie);
        softly.assertAll();

        logger.info("sortByRegistrationDateThenName test completed");
    }

    @Test
    @DisplayName("Sorting should not modify the original repository")
    void testSortingDoesNotModifyRepository() {
        logger.info("Testing repository immutability on sorting");

        List<User> original = userRepository.getAll();
        userRepository.sortByName();
        userRepository.sortByEmail();
        userRepository.sortByRegistrationDate();
        userRepository.sortByRegistrationDateThenName();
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
        softly.assertThat(emptyRepo.sortByName()).isEmpty();
        softly.assertThat(emptyRepo.sortByEmail()).isEmpty();
        softly.assertThat(emptyRepo.sortByRegistrationDate()).isEmpty();
        softly.assertThat(emptyRepo.sortByRegistrationDateThenName()).isEmpty();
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
        softly.assertThat(singleRepo.sortByName()).containsExactly(single);
        softly.assertThat(singleRepo.sortByEmail()).containsExactly(single);
        softly.assertThat(singleRepo.sortByRegistrationDate()).containsExactly(single);
        softly.assertThat(singleRepo.sortByRegistrationDateThenName()).containsExactly(single);
        softly.assertAll();

        logger.info("Single user sorting test completed");
    }

    @Test
    @DisplayName("findByNameContaining should find users by partial name")
    void testFindByNameContaining() {
        List<User> results = userRepository.findByNameContaining("ali");

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(results).containsExactly(alice);
        softly.assertAll();
    }

    @Test
    @DisplayName("findByNameContaining with empty or null should return empty list")
    void testFindByNameContainingEmptyOrNull() {
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(userRepository.findByNameContaining("")).isEmpty();
        softly.assertThat(userRepository.findByNameContaining(null)).isEmpty();
        softly.assertAll();
    }

    @Test
    @DisplayName("findByDomain should find users by domain")
    void testFindByDomain() {
        List<User> gmailUsers = userRepository.findByDomain("gmail.com");

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(gmailUsers).containsExactlyInAnyOrder(alice, charlie);
        softly.assertAll();
    }

    @Test
    @DisplayName("findByDomain with empty or null should return empty list")
    void testFindByDomainEmptyOrNull() {
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(userRepository.findByDomain("")).isEmpty();
        softly.assertThat(userRepository.findByDomain(null)).isEmpty();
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
    @DisplayName("getUserCountByDomain should count users correctly")
    void testGetUserCountByDomain() {
        Map<String, Long> counts = userRepository.getUserCountByDomain();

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

    // === ДОДАТКОВІ ТЕСТИ ДЛЯ ПОКРАЩЕННЯ ПОКРИТТЯ ===

    @Test
    @DisplayName("findByNameContaining should be case insensitive")
    void testFindByNameContainingCaseInsensitive() {
        List<User> results = userRepository.findByNameContaining("ALICE");

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(results).containsExactly(alice);
        softly.assertAll();
    }

    @Test
    @DisplayName("findByDomain should be case insensitive")
    void testFindByDomainCaseInsensitive() {
        List<User> results = userRepository.findByDomain("GMAIL.COM");

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(results).containsExactlyInAnyOrder(alice, charlie);
        softly.assertAll();
    }

    @Test
    @DisplayName("findByRegistrationDateRange with null parameters should return empty list")
    void testFindByRegistrationDateRangeWithNulls() {
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(userRepository.findByRegistrationDateRange(null, LocalDate.now())).isEmpty();
        softly.assertThat(userRepository.findByRegistrationDateRange(LocalDate.now(), null)).isEmpty();
        softly.assertThat(userRepository.findByRegistrationDateRange(null, null)).isEmpty();
        softly.assertAll();
    }

    @Test
    @DisplayName("Users with same registration date should be sorted by name")
    void testSortByRegistrationDateThenNameWithSameDates() {
        // Додаємо користувача з тією ж датою реєстрації що й alice
        User aliceClone = new User("alice2", "alice2@gmail.com", LocalDate.of(2023, 1, 10));
        userRepository.add(aliceClone);

        List<User> sorted = userRepository.sortByRegistrationDateThenName();

        SoftAssertions softly = new SoftAssertions();
        // bob (2022-05-15), alice (2023-01-10), alice2 (2023-01-10), charlie (2023-03-20)
        softly.assertThat(sorted.get(0)).isEqualTo(bob);
        softly.assertThat(sorted.get(1)).isEqualTo(alice);
        softly.assertThat(sorted.get(2)).isEqualTo(aliceClone);
        softly.assertThat(sorted.get(3)).isEqualTo(charlie);
        softly.assertAll();
    }

    @Test
    @DisplayName("Repository should handle duplicate domain counting correctly")
    void testDuplicateDomainCounting() {
        // Додаємо ще одного користувача з gmail.com
        User david = new User("david", "david@gmail.com", LocalDate.now());
        userRepository.add(david);

        Map<String, Long> counts = userRepository.getUserCountByDomain();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(counts.get("gmail.com")).isEqualTo(3L);
        softly.assertThat(counts.get("yahoo.com")).isEqualTo(1L);
        softly.assertAll();
    }

    @Test
    @DisplayName("Empty repository should return empty results for all operations")
    void testEmptyRepositoryOperations() {
        UserRepository emptyRepo = new UserRepository();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(emptyRepo.findByNameContaining("test")).isEmpty();
        softly.assertThat(emptyRepo.findByDomain("gmail.com")).isEmpty();
        softly.assertThat(emptyRepo.findByRegistrationDateRange(LocalDate.now(), LocalDate.now())).isEmpty();
        softly.assertThat(emptyRepo.groupByEmailDomain()).isEmpty();
        softly.assertThat(emptyRepo.getUserCountByDomain()).isEmpty();
        softly.assertThat(emptyRepo.getTotalUsers()).isEqualTo(0L);
        softly.assertAll();
    }

    @Test
    @DisplayName("Repository operations should work with special characters in names")
    void testSpecialCharactersInNames() {
        User specialUser = new User("josé-maría", "jose@example.com", LocalDate.now());
        userRepository.add(specialUser);

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(userRepository.findByNameContaining("josé")).containsExactly(specialUser);
        softly.assertThat(userRepository.findByNameContaining("maría")).containsExactly(specialUser);
        softly.assertAll();
    }
}