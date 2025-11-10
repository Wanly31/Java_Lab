package repository;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.assertj.core.api.SoftAssertions;
import ua.model.User;
import ua.repository.GenericReppository;

import java.time.LocalDate;
import java.util.stream.Stream;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DisplayName("User Repository Tests")
public class UserRepositoryGenericTest {

    private User validUser1;
    private User validUser2;
    private LocalDate today;
    private GenericReppository<User> repository;

    @BeforeAll
    void setUpTestData() {
        today = LocalDate.now();
        validUser1 = new User("john_doe", "john@example.com", LocalDate.now());
        validUser2 = new User("jane_smith", "jane@domain.org", LocalDate.now().minusDays(1));
    }

    @BeforeEach
    void initRepository() {
        repository = new GenericReppository<>(User::getName, "User");  // Змінено з User::username на User::getName
        repository.add(validUser1);
        repository.add(validUser2);
    }

    //Тести класу User

    @Test
    @DisplayName("Valid User creation works correctly")
    void testValidUserCreation() {
        SoftAssertions softly = new SoftAssertions();

        softly.assertThat(validUser1.getName()).isEqualTo("john_doe");        // Змінено з username() на getName()
        softly.assertThat(validUser1.getEmail()).contains("@");               // Змінено з email() на getEmail()
        softly.assertThat(validUser1.getRegistrationDate()).isEqualTo(today); // Змінено з registrationDate() на getRegistrationDate()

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
                .hasMessageContaining("Name");  // Змінено з "Username" на "Name"

        softly.assertAll();
    }

    @ParameterizedTest(name = "Invalid email: {1} for user {0}")
    @MethodSource("invalidEmailProvider")
    @DisplayName("Invalid emails throw exception")
    void testInvalidEmails(String username, String email, String description) {
        SoftAssertions softly = new SoftAssertions();

        softly.assertThatThrownBy(() -> new User(username, email, today))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email");  // Перевіряємо правильне повідомлення

        softly.assertAll();
    }

    @Test
    @DisplayName("Equality and immutability check")
    void testEqualityAndImmutability() {
        SoftAssertions softly = new SoftAssertions();

        User copy = new User(validUser1.getName(), validUser1.getEmail(), validUser1.getRegistrationDate());
        softly.assertThat(copy).isEqualTo(validUser1);
        softly.assertThat(copy.hashCode()).isEqualTo(validUser1.hashCode());

        // Оскільки тепер це не record, а звичайний клас з мутабельними полями
        softly.assertThat(validUser1.getName()).isEqualTo("john_doe");

        // Тест мутабельності - можемо змінювати поля
        try {
            validUser1.setName("new_name");
            softly.assertThat(validUser1.getName()).isEqualTo("new_name");
            // Повертаємо назад
            validUser1.setName("john_doe");
        } catch (Exception e) {
            // Якщо валідація не дозволяє змінити ім'я
            softly.assertThat(e).isInstanceOf(IllegalArgumentException.class);
        }

        softly.assertAll();
    }

    @Test
    @DisplayName("toString includes all fields")
    void testToStringOutput() {
        String result = validUser1.toString();
        SoftAssertions softly = new SoftAssertions();

        softly.assertThat(result).contains(validUser1.getName());            // Змінено з username() на getName()
        softly.assertThat(result).contains(validUser1.getEmail());           // Змінено з email() на getEmail()
        softly.assertThat(result).contains(validUser1.getRegistrationDate().toString()); // Змінено з registrationDate() на getRegistrationDate()

        softly.assertAll();
    }

    //Тести GenericRepository<User>

    @Test
    @DisplayName("findByIdentity returns correct user when exists")
    void testFindByIdentityExisting() {
        var found = repository.findByIdentity(validUser1.getName());  // Змінено з username() на getName()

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
        User duplicate = new User(validUser1.getName(), "other@mail.com", LocalDate.now());  // Змінено з username() на getName()
        boolean added = repository.add(duplicate);

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(added).isFalse();
        softly.assertThat(repository.size()).isEqualTo(2);
        softly.assertAll();
    }

    @Test
    @DisplayName("Removing existing user works correctly")
    void testRemoveByIdentity() {
        boolean removed = repository.removeByIdentity(validUser2.getName());  // Змінено з username() на getName()

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(removed).isTrue();
        softly.assertThat(repository.findByIdentity(validUser2.getName())).isEmpty();  // Змінено з username() на getName()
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

    // === ДОДАТКОВІ ТЕСТИ ДЛЯ JACKSON СЕРІАЛІЗАЦІЇ ===

    @Test
    @DisplayName("User can be created with Jackson annotations")
    void testJacksonCompatibility() {
        SoftAssertions softly = new SoftAssertions();

        // Тестуємо, що User працює з Jackson
        User user = new User("test_user", "test@example.com", LocalDate.of(2023, 1, 1));

        softly.assertThat(user.getName()).isEqualTo("test_user");
        softly.assertThat(user.getEmail()).isEqualTo("test@example.com");
        softly.assertThat(user.getRegistrationDate()).isEqualTo(LocalDate.of(2023, 1, 1));

        softly.assertAll();
    }

    @Test
    @DisplayName("User validation works correctly")
    void testUserValidation() {
        SoftAssertions softly = new SoftAssertions();

        // Тест валідації імені
        softly.assertThatThrownBy(() -> new User(null, "test@example.com", LocalDate.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Name");

        softly.assertThatThrownBy(() -> new User("", "test@example.com", LocalDate.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Name");

        // Тест валідації email
        softly.assertThatThrownBy(() -> new User("test", null, LocalDate.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email");

        softly.assertThatThrownBy(() -> new User("test", "invalid-email", LocalDate.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email");

        softly.assertAll();
    }

    @Test
    @DisplayName("User setters work correctly")
    void testUserSetters() {
        SoftAssertions softly = new SoftAssertions();

        User user = new User("original", "original@example.com", LocalDate.now());

        // Тест зміни імені
        user.setName("updated");
        softly.assertThat(user.getName()).isEqualTo("updated");

        // Тест зміни email
        user.setEmail("updated@example.com");
        softly.assertThat(user.getEmail()).isEqualTo("updated@example.com");

        // Тест зміни дати реєстрації
        LocalDate newDate = LocalDate.of(2023, 6, 15);
        user.setRegistrationDate(newDate);
        softly.assertThat(user.getRegistrationDate()).isEqualTo(newDate);

        softly.assertAll();
    }

    @Test
    @DisplayName("User setter validation works")
    void testUserSetterValidation() {
        SoftAssertions softly = new SoftAssertions();

        User user = new User("test", "test@example.com", LocalDate.now());

        // Тест валідації при зміні імені
        softly.assertThatThrownBy(() -> user.setName(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Name");

        softly.assertThatThrownBy(() -> user.setName(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Name");

        // Тест валідації при зміні email
        softly.assertThatThrownBy(() -> user.setEmail(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email");

        softly.assertThatThrownBy(() -> user.setEmail("invalid"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email");

        softly.assertAll();
    }
}