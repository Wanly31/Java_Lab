package repository;

import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.exceptions.InvalidDataException;
import ua.model.User;
import ua.repository.UserRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Enhanced UserRepository Sorting, Filtering and Validation Tests")
class UserRepositoryTest {

    private static final Logger logger = LoggerFactory.getLogger(UserRepositoryTest.class);

    private UserRepository userRepository;
    private User alice;
    private User bob;
    private User charlie;

    @BeforeEach
    void setUp() throws InvalidDataException {
        logger.info("Setting up test data");

        userRepository = new UserRepository();

        try {
            // Create users with valid data and proper exception handling
            alice = new User("alice", "alice@gmail.com", LocalDate.of(2023, 1, 10));
            bob = new User("bob", "bob@yahoo.com", LocalDate.of(2022, 5, 15));
            charlie = new User("charlie", "charlie@gmail.com", LocalDate.of(2023, 3, 20));

            userRepository.add(alice);
            userRepository.add(bob);
            userRepository.add(charlie);

            logger.info("Test setup completed with {} users", userRepository.size());
        } catch (InvalidDataException e) {
            logger.error("Failed to set up test data: {}", e.getMessage());
            throw e;
        }
    }

    // ===================== Validation Tests =====================

    @Test
    @DisplayName("Should successfully add valid user with validation")
    void testAddValidUserWithValidation() throws InvalidDataException {
        User validUser = new User("diana", "diana@example.com", LocalDate.of(2023, 6, 1));
        int initialSize = userRepository.size();

        boolean added = userRepository.addWithValidation(validUser);

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(added).isTrue();
        softly.assertThat(userRepository.size()).isEqualTo(initialSize + 1);
        softly.assertThat(userRepository.contains(validUser)).isTrue();
        softly.assertAll();

        logger.info("Successfully added valid user with validation");
    }

    @Test
    @DisplayName("Should reject null user with validation")
    void testAddNullUserWithValidation() {
        assertThatThrownBy(() -> userRepository.addWithValidation(null))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("cannot be null");

        logger.info("Correctly rejected null user with validation");
    }

    @Test
    @DisplayName("Should demonstrate that invalid users cannot be created")
    void testInvalidUserCreationPrevention() {
        logger.info("Testing that invalid users cannot be created");

        // Test multiple validation errors
        assertThatThrownBy(() ->
                new User("", "invalid-email", LocalDate.now().plusDays(10))
        )
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("name: cannot be empty")
                .hasMessageContaining("email: must be a valid email address")
                .hasMessageContaining("registrationDate: cannot be in the future");

        logger.info("Invalid user creation prevention test passed");
    }

    @Test
    @DisplayName("Should handle user setter validation")
    void testUserSetterValidation() throws InvalidDataException {
        User testUser = new User("setter_test", "setter@example.com", LocalDate.of(2023, 1, 1));

        // Valid setters should work
        assertThatCode(() -> testUser.setName("updated_name")).doesNotThrowAnyException();
        assertThat(testUser.getName()).isEqualTo("updated_name");

        assertThatCode(() -> testUser.setEmail("updated@example.com")).doesNotThrowAnyException();
        assertThat(testUser.getEmail()).isEqualTo("updated@example.com");

        // Invalid setters should throw exceptions
        assertThatThrownBy(() -> testUser.setName(""))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("name: cannot be empty");

        assertThatThrownBy(() -> testUser.setEmail("invalid-email"))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("email: must be a valid email address");

        logger.info("User setter validation test passed");
    }

    // ===================== Sorting Tests =====================

    @Test
    @DisplayName("sortByName should sort users alphabetically by name")
    void testSortByName() {
        logger.info("Testing sortByName");
        List<User> sorted = userRepository.sortByName();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(sorted).hasSize(3);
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
        softly.assertThat(sorted).hasSize(3);
        // alice@gmail.com, bob@yahoo.com, charlie@gmail.com (alphabetical by email)
        softly.assertThat(sorted.get(0)).isEqualTo(alice);
        softly.assertThat(sorted.get(1)).isEqualTo(bob);
        softly.assertThat(sorted.get(2)).isEqualTo(charlie);
        softly.assertAll();

        logger.info("sortByEmail test completed");
    }

    @Test
    @DisplayName("sortByRegistrationDate should sort users by registration date")
    void testSortByRegistrationDate() {
        logger.info("Testing sortByRegistrationDate");
        List<User> sorted = userRepository.sortByRegistrationDate();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(sorted).hasSize(3);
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
        softly.assertThat(sorted).hasSize(3);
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
    void testSortingSingleUser() throws InvalidDataException {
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

    // ===================== Search and Filter Tests =====================

    @Test
    @DisplayName("findByNameContaining should find users by partial name")
    void testFindByNameContaining() {
        List<User> results = userRepository.findByNameContaining("ali");

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(results).hasSize(1);
        softly.assertThat(results).containsExactly(alice);
        softly.assertAll();

        logger.info("findByNameContaining test passed");
    }

    @Test
    @DisplayName("findByNameContaining with empty or null should return empty list")
    void testFindByNameContainingEmptyOrNull() {
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(userRepository.findByNameContaining("")).isEmpty();
        softly.assertThat(userRepository.findByNameContaining(null)).isEmpty();
        softly.assertThat(userRepository.findByNameContaining("   ")).isEmpty();
        softly.assertAll();

        logger.info("Empty/null name search test passed");
    }

    @Test
    @DisplayName("findByNameContaining should be case insensitive")
    void testFindByNameContainingCaseInsensitive() {
        List<User> results = userRepository.findByNameContaining("ALICE");

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(results).hasSize(1);
        softly.assertThat(results).containsExactly(alice);
        softly.assertAll();

        logger.info("Case insensitive name search test passed");
    }

    @Test
    @DisplayName("findByDomain should find users by domain")
    void testFindByDomain() {
        List<User> gmailUsers = userRepository.findByDomain("gmail.com");

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(gmailUsers).hasSize(2);
        softly.assertThat(gmailUsers).containsExactlyInAnyOrder(alice, charlie);
        softly.assertAll();

        logger.info("findByDomain test passed");
    }

    @Test
    @DisplayName("findByDomain with empty or null should return empty list")
    void testFindByDomainEmptyOrNull() {
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(userRepository.findByDomain("")).isEmpty();
        softly.assertThat(userRepository.findByDomain(null)).isEmpty();
        softly.assertThat(userRepository.findByDomain("   ")).isEmpty();
        softly.assertAll();

        logger.info("Empty/null domain search test passed");
    }

    @Test
    @DisplayName("findByDomain should be case insensitive")
    void testFindByDomainCaseInsensitive() {
        List<User> results = userRepository.findByDomain("GMAIL.COM");

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(results).hasSize(2);
        softly.assertThat(results).containsExactlyInAnyOrder(alice, charlie);
        softly.assertAll();

        logger.info("Case insensitive domain search test passed");
    }

    @Test
    @DisplayName("findByRegistrationDateRange should find users within range")
    void testFindByRegistrationDateRange() {
        List<User> results = userRepository.findByRegistrationDateRange(
                LocalDate.of(2022, 1, 1),
                LocalDate.of(2023, 1, 10)
        );

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(results).hasSize(2);
        softly.assertThat(results).containsExactlyInAnyOrder(alice, bob);
        softly.assertAll();

        logger.info("Date range search test passed");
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

        logger.info("Invalid date range test passed");
    }

    @Test
    @DisplayName("findByRegistrationDateRange with null parameters should return empty list")
    void testFindByRegistrationDateRangeWithNulls() {
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(userRepository.findByRegistrationDateRange(null, LocalDate.now())).isEmpty();
        softly.assertThat(userRepository.findByRegistrationDateRange(LocalDate.now(), null)).isEmpty();
        softly.assertThat(userRepository.findByRegistrationDateRange(null, null)).isEmpty();
        softly.assertAll();

        logger.info("Null date range parameters test passed");
    }

    // ===================== Grouping and Counting Tests =====================

    @Test
    @DisplayName("groupByEmailDomain should group users correctly")
    void testGroupByEmailDomain() {
        Map<String, List<User>> grouped = userRepository.groupByEmailDomain();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(grouped).hasSize(2);
        softly.assertThat(grouped.get("gmail.com")).hasSize(2);
        softly.assertThat(grouped.get("gmail.com")).containsExactlyInAnyOrder(alice, charlie);
        softly.assertThat(grouped.get("yahoo.com")).hasSize(1);
        softly.assertThat(grouped.get("yahoo.com")).containsExactly(bob);
        softly.assertAll();

        logger.info("groupByEmailDomain test passed");
    }

    @Test
    @DisplayName("getUserCountByDomain should count users correctly")
    void testGetUserCountByDomain() {
        Map<String, Long> counts = userRepository.getUserCountByDomain();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(counts).hasSize(2);
        softly.assertThat(counts.get("gmail.com")).isEqualTo(2L);
        softly.assertThat(counts.get("yahoo.com")).isEqualTo(1L);
        softly.assertAll();

        logger.info("getUserCountByDomain test passed");
    }

    @Test
    @DisplayName("getTotalUsers should return total number of users")
    void testGetTotalUsers() {
        long total = userRepository.getTotalUsers();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(total).isEqualTo(3L);
        softly.assertAll();

        logger.info("getTotalUsers test passed");
    }

    // ===================== Advanced Test Scenarios =====================

    @Test
    @DisplayName("Users with same registration date should be sorted by name")
    void testSortByRegistrationDateThenNameWithSameDates() throws InvalidDataException {
        // Add user with same registration date as alice
        User aliceClone = new User("alice2", "alice2@gmail.com", LocalDate.of(2023, 1, 10));
        userRepository.add(aliceClone);

        List<User> sorted = userRepository.sortByRegistrationDateThenName();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(sorted).hasSize(4);
        // bob (2022-05-15), alice (2023-01-10), alice2 (2023-01-10), charlie (2023-03-20)
        softly.assertThat(sorted.get(0)).isEqualTo(bob);
        softly.assertThat(sorted.get(1)).isEqualTo(alice);
        softly.assertThat(sorted.get(2)).isEqualTo(aliceClone);
        softly.assertThat(sorted.get(3)).isEqualTo(charlie);
        softly.assertAll();

        logger.info("Same date sorting test passed");
    }

    @Test
    @DisplayName("Repository should handle duplicate domain counting correctly")
    void testDuplicateDomainCounting() throws InvalidDataException {
        // Add another gmail user
        User david = new User("david", "david@gmail.com", LocalDate.now().minusDays(5));
        userRepository.add(david);

        Map<String, Long> counts = userRepository.getUserCountByDomain();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(counts.get("gmail.com")).isEqualTo(3L);
        softly.assertThat(counts.get("yahoo.com")).isEqualTo(1L);
        softly.assertAll();

        logger.info("Duplicate domain counting test passed");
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

        logger.info("Empty repository operations test passed");
    }

    @Test
    @DisplayName("Repository operations should work with special characters in names")
    void testSpecialCharactersInNames() throws InvalidDataException {
        User specialUser = new User("josé-maría", "jose@example.com", LocalDate.now().minusDays(10));
        userRepository.add(specialUser);

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(userRepository.findByNameContaining("josé")).containsExactly(specialUser);
        softly.assertThat(userRepository.findByNameContaining("maría")).containsExactly(specialUser);
        softly.assertThat(userRepository.findByNameContaining("josé-maría")).containsExactly(specialUser);
        softly.assertAll();

        logger.info("Special characters test passed");
    }

    @Test
    @DisplayName("Repository should preserve data integrity through all operations")
    void testDataIntegrityPreservation() throws InvalidDataException {
        User testUser = new User("integrity_test", "integrity@example.com", LocalDate.of(2023, 6, 15));
        userRepository.addWithValidation(testUser);

        // Perform various operations
        List<User> sorted = userRepository.sortByName();
        List<User> filtered = userRepository.findByNameContaining("integrity");
        Map<String, List<User>> grouped = userRepository.groupByEmailDomain();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(sorted).contains(testUser);
        softly.assertThat(filtered).contains(testUser);
        softly.assertThat(grouped.get("example.com")).contains(testUser);

        // Verify data integrity
        User retrievedUser = filtered.get(0);
        softly.assertThat(retrievedUser.getName()).isEqualTo("integrity_test");
        softly.assertThat(retrievedUser.getEmail()).isEqualTo("integrity@example.com");
        softly.assertThat(retrievedUser.getRegistrationDate()).isEqualTo(LocalDate.of(2023, 6, 15));
        softly.assertAll();

        logger.info("Data integrity preservation test passed");
    }

    @Test
    @DisplayName("Should handle edge case valid user data")
    void testEdgeCaseValidData() throws InvalidDataException {
        // Edge case but valid data
        User edgeUser = new User("A", "a@b.co", LocalDate.of(1900, 1, 1));

        boolean added = userRepository.addWithValidation(edgeUser);

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(added).isTrue();
        softly.assertThat(userRepository.contains(edgeUser)).isTrue();
        softly.assertThat(edgeUser.getName()).isEqualTo("A");
        softly.assertThat(edgeUser.getEmail()).isEqualTo("a@b.co");
        softly.assertAll();

        logger.info("Edge case valid data test passed");
    }
}