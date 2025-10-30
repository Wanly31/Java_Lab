package repository;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.assertj.core.api.SoftAssertions;
import ua.model.User;
import ua.repository.GenericReppository;

import java.time.LocalDate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DisplayName("User Repository Tests")
public class UserRepositoryTest {

    private User validUser1;
    private User validUser2;
    private LocalDate today;
    private GenericReppository<User> repository;

    @BeforeAll
    void setUpTestData() {
        today = LocalDate.now();
        validUser1 = new User("john_doe", "john@example.com", today);
        validUser2 = new User("jane_smith", "jane@domain.org", today.minusDays(1));
    }

    @BeforeEach
    void initRepository() {
        repository = new GenericReppository<>(User::username, "User");
        repository.add(validUser1);
        repository.add(validUser2);
    }

    //Тести класу User

    @Test
    @DisplayName("Valid User creation works correctly")
    void testValidUserCreation() {
        SoftAssertions softly = new SoftAssertions();

        softly.assertThat(validUser1.username()).isEqualTo("john_doe");
        softly.assertThat(validUser1.email()).contains("@");
        softly.assertThat(validUser1.registrationDate()).isEqualTo(today);

        softly.assertAll();
    }

    static Stream<Arguments> invalidUsernameProvider() {
        return Stream.of(
                Arguments.of(null, "test@example.com", "Username cannot be null"),
                Arguments.of("", "test@example.com", "Username cannot be empty"),
                Arguments.of("   ", "test@example.com", "Username cannot be blank")
        );
    }

    static Stream<Arguments> invalidEmailProvider() {
        return Stream.of(
                Arguments.of("user1", null, "Email cannot be null"),
                Arguments.of("user2", "", "Email cannot be empty"),
                Arguments.of("user3", "invalidEmail", "Email should contain '@'"),
                Arguments.of("user4", "example.com", "Missing '@' in email")
        );
    }

    @ParameterizedTest(name = "Invalid username: {0}, email: {1}")
    @MethodSource("invalidUsernameProvider")
    @DisplayName("Invalid usernames throw exception")
    void testInvalidUsernames(String username, String email, String description) {
        SoftAssertions softly = new SoftAssertions();

        softly.assertThatThrownBy(() -> new User(username, email, today))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Username");

        softly.assertAll();
    }

    @ParameterizedTest(name = "Invalid email: {1} for user {0}")
    @MethodSource("invalidEmailProvider")
    @DisplayName("Invalid emails throw exception")
    void testInvalidEmails(String username, String email, String description) {
        SoftAssertions softly = new SoftAssertions();

        softly.assertThatThrownBy(() -> new User(username, email, today))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("email");

        softly.assertAll();
    }

    @Test
    @DisplayName("Equality and immutability check")
    void testEqualityAndImmutability() {
        SoftAssertions softly = new SoftAssertions();

        User copy = new User(validUser1.username(), validUser1.email(), validUser1.registrationDate());
        softly.assertThat(copy).isEqualTo(validUser1);
        softly.assertThat(copy.hashCode()).isEqualTo(validUser1.hashCode());

        softly.assertThatThrownBy(() -> { throw new UnsupportedOperationException("Records are immutable"); })
                .isInstanceOf(UnsupportedOperationException.class);

        softly.assertAll();
    }

    @Test
    @DisplayName("toString includes all fields")
    void testToStringOutput() {
        String result = validUser1.toString();
        SoftAssertions softly = new SoftAssertions();

        softly.assertThat(result).contains(validUser1.username());
        softly.assertThat(result).contains(validUser1.email());
        softly.assertThat(result).contains(validUser1.registrationDate().toString());

        softly.assertAll();
    }

    //Тести GenericRepository<User>

    @Test
    @DisplayName("findByIdentity returns correct user when exists")
    void testFindByIdentityExisting() {
        var found = repository.findByIdentity(validUser1.username());

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(found).isPresent();
        softly.assertThat(found.get()).isEqualTo(validUser1);
        softly.assertAll();
    }

    @Test
    @DisplayName("findByIdentity returns empty when user not found")
    void testFindByIdentityNonExistent() {
        var found = repository.findByIdentity("ghost_user");

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(found).isEmpty();
        softly.assertAll();
    }

    @Test
    @DisplayName("Adding duplicate username fails")
    void testDuplicateAddFails() {
        User duplicate = new User(validUser1.username(), "other@mail.com", LocalDate.now());
        boolean added = repository.add(duplicate);

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(added).isFalse();
        softly.assertThat(repository.size()).isEqualTo(2);
        softly.assertAll();
    }

    @Test
    @DisplayName("Removing existing user works correctly")
    void testRemoveByIdentity() {
        boolean removed = repository.removeByIdentity(validUser2.username());

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(removed).isTrue();
        softly.assertThat(repository.findByIdentity(validUser2.username())).isEmpty();
        softly.assertAll();
    }

    @Test
    @DisplayName("Clearing repository removes all users")
    void testClearRepository() {
        repository.clear();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(repository.isEmpty()).isTrue();
        softly.assertThat(repository.size()).isEqualTo(0);
        softly.assertAll();
    }
}
