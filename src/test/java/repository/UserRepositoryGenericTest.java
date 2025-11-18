package repository;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.assertj.core.api.SoftAssertions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.exceptions.InvalidDataException;
import ua.model.User;
import ua.repository.GenericReppository;
import ua.repository.UserRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DisplayName("Enhanced User Repository Tests with Validation")
public class UserRepositoryGenericTest {

    private static final Logger logger = LoggerFactory.getLogger(UserRepositoryGenericTest.class);

    private User validUser1;
    private User validUser2;
    private User validUser3;
    private LocalDate today;
    private GenericReppository<User> repository;
    private UserRepository userRepository;

    @BeforeAll
    void setUpTestData() throws InvalidDataException {
        logger.info("Setting up test data for UserRepositoryGenericTest");
        today = LocalDate.now();

        try {
            validUser1 = new User("john_doe", "john@example.com", today);
            validUser2 = new User("jane_smith", "jane@domain.org", today.minusDays(1));
            validUser3 = new User("alice_wonder", "alice@test.com", today.minusDays(30));
            logger.info("Successfully created test users");
        } catch (InvalidDataException e) {
            logger.error("Failed to create test users: {}", e.getMessage());
            throw e;
        }
    }

    @BeforeEach
    void initRepository() throws InvalidDataException {
        repository = new GenericReppository<>(User::getName, "User");
        userRepository = new UserRepository();

        repository.add(validUser1);
        repository.add(validUser2);
        userRepository.add(validUser1);
        userRepository.add(validUser2);
        userRepository.add(validUser3);

        logger.debug("Initialized repositories with test data");
    }

    // ===================== User Model Validation Tests =====================

    @Test
    @DisplayName("Valid User creation works correctly")
    void testValidUserCreation() {
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(validUser1.getName()).isEqualTo("john_doe");
        softly.assertThat(validUser1.getEmail()).contains("@");
        softly.assertThat(validUser1.getRegistrationDate()).isEqualTo(today);
        softly.assertAll();

        logger.info("Valid user creation test passed");
    }

    @Test
    @DisplayName("Invalid User creation with multiple errors")
    void testInvalidUserCreationMultipleErrors() {
        logger.info("Testing invalid user creation with multiple validation errors");

        assertThatThrownBy(() -> new User("", "invalid-email", LocalDate.now().plusDays(10)))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("name: cannot be empty")
                .hasMessageContaining("email: must be a valid email address")
                .hasMessageContaining("registrationDate: cannot be in the future");

        logger.info("Multiple validation errors test passed");
    }

    static Stream<Arguments> invalidUsernameProvider() {
        return Stream.of(
                Arguments.of(null, "test@example.com", "Username cannot be null"),
                Arguments.of("", "test@example.com", "Username cannot be empty"),
                Arguments.of("   ", "test@example.com", "Username cannot be blank"),
                Arguments.of("a".repeat(101), "test@example.com", "Username too long")
        );
    }

    static Stream<Arguments> invalidEmailProvider() {
        return Stream.of(
                Arguments.of("user1", null, "Email cannot be null"),
                Arguments.of("user2", "", "Email cannot be empty"),
                Arguments.of("user3", "invalidEmail", "Email should contain '@'"),
                Arguments.of("user4", "example.com", "Missing '@' in email"),
                Arguments.of("user5", "a".repeat(250) + "@example.com", "Email too long")
        );
    }

    @ParameterizedTest(name = "Invalid username: {0}")
    @MethodSource("invalidUsernameProvider")
    @DisplayName("Invalid usernames throw InvalidDataException")
    void testInvalidUsernames(String username, String email, String description) {
        assertThatThrownBy(() -> new User(username, email, today))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("name:");

        logger.debug("Invalid username test passed for: {}", description);
    }

    @ParameterizedTest(name = "Invalid email: {1}")
    @MethodSource("invalidEmailProvider")
    @DisplayName("Invalid emails throw InvalidDataException")
    void testInvalidEmails(String username, String email, String description) {
        assertThatThrownBy(() -> new User(username, email, today))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("email:");

        logger.debug("Invalid email test passed for: {}", description);
    }

    @Test
    @DisplayName("User setter validation works correctly")
    void testUserSetterValidation() throws InvalidDataException {
        User user = new User("test_user", "test@example.com", today);

        SoftAssertions softly = new SoftAssertions();

        // Valid updates should work
        softly.assertThatCode(() -> user.setName("updated_name")).doesNotThrowAnyException();
        softly.assertThatCode(() -> user.setEmail("updated@example.com")).doesNotThrowAnyException();
        softly.assertThat(user.getName()).isEqualTo("updated_name");
        softly.assertThat(user.getEmail()).isEqualTo("updated@example.com");

        // Invalid updates should throw exceptions
        softly.assertThatThrownBy(() -> user.setName("")).isInstanceOf(InvalidDataException.class);
        softly.assertThatThrownBy(() -> user.setEmail("invalid")).isInstanceOf(InvalidDataException.class);

        softly.assertAll();
        logger.info("User setter validation test passed");
    }

    @Test
    @DisplayName("User equality and immutability check")
    void testEqualityAndHashCode() throws InvalidDataException {
        User copy = new User(validUser1.getName(), validUser1.getEmail(), validUser1.getRegistrationDate());

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(copy).isEqualTo(validUser1);
        softly.assertThat(copy.hashCode()).isEqualTo(validUser1.hashCode());
        softly.assertThat(copy).isNotSameAs(validUser1);
        softly.assertAll();

        logger.info("User equality test passed");
    }

    @Test
    @DisplayName("User toString includes all fields")
    void testToStringOutput() {
        String result = validUser1.toString();
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(result).contains(validUser1.getName());
        softly.assertThat(result).contains(validUser1.getEmail());
        softly.assertThat(result).contains(validUser1.getRegistrationDate().toString());
        softly.assertAll();

        logger.info("User toString test passed");
    }

    // ===================== GenericRepository Tests =====================

    @Test
    @DisplayName("GenericRepository findByIdentity works correctly")
    void testFindByIdentityExisting() {
        var found = repository.findByIdentity(validUser1.getName());

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(found).isPresent();
        softly.assertThat(found.get()).isEqualTo(validUser1);
        softly.assertAll();

        logger.info("FindByIdentity test passed");
    }

    @Test
    @DisplayName("GenericRepository returns empty for non-existent user")
    void testFindByIdentityNonExistent() {
        var found = repository.findByIdentity("ghost_user");
        assertThat(found).isEmpty();

        logger.info("Non-existent user test passed");
    }

    @Test
    @DisplayName("Adding valid user with validation works")
    void testAddWithValidation() throws InvalidDataException {
        User newUser = new User("bob_builder", "bob@builder.com", today.minusDays(5));
        int initialSize = repository.size();

        boolean added = repository.addWithValidation(newUser);

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(added).isTrue();
        softly.assertThat(repository.size()).isEqualTo(initialSize + 1);
        softly.assertThat(repository.contains(newUser)).isTrue();
        softly.assertAll();

        logger.info("Add with validation test passed");
    }

    @Test
    @DisplayName("Adding null user with validation throws exception")
    void testAddNullWithValidation() {
        assertThatThrownBy(() -> repository.addWithValidation(null))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("cannot be null");

        logger.info("Add null validation test passed");
    }

    @Test
    @DisplayName("Removing existing user works correctly")
    void testRemoveByIdentity() {
        boolean removed = repository.removeByIdentity(validUser2.getName());

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(removed).isTrue();
        softly.assertThat(repository.findByIdentity(validUser2.getName())).isEmpty();
        softly.assertThat(repository.size()).isEqualTo(1);
        softly.assertAll();

        logger.info("Remove by identity test passed");
    }

    @Test
    @DisplayName("Repository sorting works correctly")
    void testRepositorySorting() {
        repository.sortByIdentity(true); // ascending
        List<User> users = repository.getAll();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(users.get(0).getName()).isEqualTo("jane_smith");
        softly.assertThat(users.get(1).getName()).isEqualTo("john_doe");
        softly.assertAll();

        logger.info("Repository sorting test passed");
    }

    @Test
    @DisplayName("Clearing repository removes all users")
    void testClearRepository() {
        repository.clear();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(repository.isEmpty()).isTrue();
        softly.assertThat(repository.size()).isEqualTo(0);
        softly.assertAll();

        logger.info("Clear repository test passed");
    }

    // ===================== UserRepository Specific Tests =====================

    @Test
    @DisplayName("UserRepository search by name containing works")
    void testFindByNameContaining() {
        List<User> found = userRepository.findByNameContaining("john");

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(found).hasSize(1);
        softly.assertThat(found.get(0)).isEqualTo(validUser1);
        softly.assertAll();

        logger.info("Find by name containing test passed");
    }

    @Test
    @DisplayName("UserRepository search by domain works")
    void testFindByDomain() {
        List<User> found = userRepository.findByDomain("example.com");

        assertThat(found).hasSize(1);
        assertThat(found.get(0)).isEqualTo(validUser1);

        logger.info("Find by domain test passed");
    }

    @Test
    @DisplayName("UserRepository date range search works")
    void testFindByRegistrationDateRange() {
        LocalDate from = today.minusDays(2);
        LocalDate to = today;

        List<User> found = userRepository.findByRegistrationDateRange(from, to);

        assertThat(found).hasSize(2);
        assertThat(found).containsExactlyInAnyOrder(validUser1, validUser2);

        logger.info("Find by date range test passed");
    }

    @Test
    @DisplayName("UserRepository grouping by email domain works")
    void testGroupByEmailDomain() {
        Map<String, List<User>> grouped = userRepository.groupByEmailDomain();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(grouped).hasSize(3); // example.com, domain.org, test.com
        softly.assertThat(grouped.get("example.com")).hasSize(1);
        softly.assertThat(grouped.get("domain.org")).hasSize(1);
        softly.assertThat(grouped.get("test.com")).hasSize(1);
        softly.assertAll();

        logger.info("Group by email domain test passed");
    }

    @Test
    @DisplayName("UserRepository user count by domain works")
    void testGetUserCountByDomain() {
        Map<String, Long> counts = userRepository.getUserCountByDomain();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(counts.get("example.com")).isEqualTo(1L);
        softly.assertThat(counts.get("domain.org")).isEqualTo(1L);
        softly.assertThat(counts.get("test.com")).isEqualTo(1L);
        softly.assertAll();

        logger.info("User count by domain test passed");
    }

    @Test
    @DisplayName("UserRepository sorting methods work correctly")
    void testUserRepositorySorting() {
        List<User> byName = userRepository.sortByName();
        List<User> byEmail = userRepository.sortByEmail();
        List<User> byDate = userRepository.sortByRegistrationDate();

        SoftAssertions softly = new SoftAssertions();
        // By name: alice, jane, john
        softly.assertThat(byName.get(0).getName()).isEqualTo("alice_wonder");
        softly.assertThat(byName.get(1).getName()).isEqualTo("jane_smith");
        softly.assertThat(byName.get(2).getName()).isEqualTo("john_doe");

        // Verify lists are not null and have correct size
        softly.assertThat(byEmail).hasSize(3);
        softly.assertThat(byDate).hasSize(3);
        softly.assertAll();

        logger.info("UserRepository sorting test passed");
    }

    // ===================== Edge Cases and Complex Scenarios =====================

    @Test
    @DisplayName("Edge case valid user data works")
    void testEdgeCaseValidData() throws InvalidDataException {
        User edgeUser = new User("A", "a@b.co", LocalDate.of(1900, 1, 1));

        boolean added = repository.addWithValidation(edgeUser);

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(added).isTrue();
        softly.assertThat(edgeUser.getName()).isEqualTo("A");
        softly.assertThat(edgeUser.getEmail()).isEqualTo("a@b.co");
        softly.assertAll();

        logger.info("Edge case valid data test passed");
    }

    @Test
    @DisplayName("Repository operations preserve data integrity")
    void testDataIntegrityPreservation() throws InvalidDataException {
        User testUser = new User("integrity_test", "integrity@example.com", today.minusDays(10));
        repository.addWithValidation(testUser);

        // Perform various operations
        List<User> allUsers = repository.getAll();
        repository.sortByIdentity("asc");
        var found = repository.findByIdentity("integrity_test");

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(allUsers).contains(testUser);
        softly.assertThat(found).isPresent();
        softly.assertThat(found.get().getName()).isEqualTo("integrity_test");
        softly.assertThat(found.get().getEmail()).isEqualTo("integrity@example.com");
        softly.assertAll();

        logger.info("Data integrity preservation test passed");
    }

    @Test
    @DisplayName("Empty repository operations work correctly")
    void testEmptyRepositoryOperations() {
        GenericReppository<User> emptyRepo = new GenericReppository<>(User::getName, "User");

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(emptyRepo.isEmpty()).isTrue();
        softly.assertThat(emptyRepo.size()).isEqualTo(0);
        softly.assertThat(emptyRepo.getAll()).isEmpty();
        softly.assertThat(emptyRepo.findByIdentity("any")).isEmpty();
        softly.assertAll();

        logger.info("Empty repository operations test passed");
    }

    @Test
    @DisplayName("Complex validation scenarios work correctly")
    void testComplexValidationScenarios() throws InvalidDataException {
        // Test user with special characters but valid
        User unicodeUser = new User("José María", "josé.maría@café.com", today.minusDays(100));

        boolean added = repository.addWithValidation(unicodeUser);

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(added).isTrue();
        softly.assertThat(unicodeUser.getName()).isEqualTo("José María");
        softly.assertThat(repository.findByIdentity("José María")).isPresent();
        softly.assertAll();

        logger.info("Complex validation scenarios test passed");
    }

    @AfterEach
    void logTestCompletion() {
        logger.debug("Test completed, repository size: {}", repository.size());
    }

    @AfterAll
    void tearDown() {
        logger.info("UserRepositoryGenericTest completed successfully");
    }
}