package persistance;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.config.AppConfig;
import ua.model.User;
import ua.exceptions.DataSerializationException;
import ua.exceptions.InvalidDataException;
import ua.persistance.PersistenceManager;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import static org.assertj.core.api.Assertions.*;

class PersistenceManagerTest {

    private static final Logger logger = LoggerFactory.getLogger(PersistenceManagerTest.class);

    @TempDir
    Path tempDir;

    private PersistenceManager persistenceManager;
    private List<User> testUsers;

    @BeforeEach
    void setUp() throws InvalidDataException {
        Properties props = new Properties();
        props.setProperty("data.json.users", tempDir.resolve("test-users.json").toString());
        props.setProperty("data.yaml.users", tempDir.resolve("test-users.yaml").toString());
        props.setProperty("test.data.user.count", "3");

        AppConfig config = new AppConfig(props);
        persistenceManager = new PersistenceManager(config);

        // Create test users with proper validation handling
        testUsers = createValidTestUsers();
    }

    /**
     * Helper method to create valid test users with proper exception handling
     */
    private List<User> createValidTestUsers() throws InvalidDataException {
        try {
            User alice = new User("alice", "alice@example.com", LocalDate.of(2023, 1, 15));
            User bob = new User("bob", "bob@test.org", LocalDate.of(2023, 6, 20));
            User charlie = new User("charlie", "charlie@demo.net", LocalDate.of(2023, 12, 5));

            logger.debug("Successfully created test users: alice, bob, charlie");
            return Arrays.asList(alice, bob, charlie);
        } catch (InvalidDataException e) {
            logger.error("Failed to create test users: {}", e.getMessage());
            throw e;
        }
    }

    @Test
    void shouldSaveAndLoadUsersInJsonFormat() throws DataSerializationException {
        // Given: valid test users
        logger.info("Testing JSON save and load functionality");

        // When: saving and loading users
        persistenceManager.save(testUsers, "users", User.class, "JSON");
        List<User> loadedUsers = persistenceManager.load("users", User.class, "JSON");

        // Then: loaded users should equal original users
        assertThat(loadedUsers)
                .isNotNull()
                .hasSize(testUsers.size())
                .isEqualTo(testUsers);

        logger.info("JSON save and load test passed successfully");
    }

    @Test
    void shouldSaveAndLoadUsersInYamlFormat() throws DataSerializationException {
        // Given: valid test users
        logger.info("Testing YAML save and load functionality");

        // When: saving and loading users
        persistenceManager.save(testUsers, "users", User.class, "YAML");
        List<User> loadedUsers = persistenceManager.load("users", User.class, "YAML");

        // Then: loaded users should equal original users
        assertThat(loadedUsers)
                .isNotNull()
                .hasSize(testUsers.size())
                .isEqualTo(testUsers);

        logger.info("YAML save and load test passed successfully");
    }

    @Test
    void shouldSaveAndLoadAllFormats() throws DataSerializationException {
        // Given: valid test users
        logger.info("Testing save and load in all supported formats");

        // When: saving in all formats and loading each
        persistenceManager.saveAllFormats(testUsers, "users", User.class);

        List<User> jsonUsers = persistenceManager.load("users", User.class, "JSON");
        List<User> yamlUsers = persistenceManager.load("users", User.class, "YAML");

        // Then: all formats should produce identical results
        assertThat(jsonUsers).isEqualTo(testUsers);
        assertThat(yamlUsers).isEqualTo(testUsers);
        assertThat(jsonUsers).isEqualTo(yamlUsers);

        logger.info("All formats save and load test passed successfully");
    }

    @Test
    void shouldThrowExceptionForNullItemsList() {
        logger.info("Testing null items list handling");

        // When/Then: saving null list should throw exception
        assertThatThrownBy(() ->
                persistenceManager.save(null, "users", User.class, "JSON")
        )
                .isInstanceOf(DataSerializationException.class)
                .hasMessageContaining("Items list cannot be null");

        logger.info("Null items list test passed successfully");
    }

    @Test
    void shouldThrowExceptionForEmptyEntityType() {
        logger.info("Testing empty entity type handling");

        // When/Then: saving with empty entity type should throw exception
        assertThatThrownBy(() ->
                persistenceManager.save(testUsers, "", User.class, "JSON")
        )
                .isInstanceOf(DataSerializationException.class)
                .hasMessageContaining("Entity type cannot be null or empty");

        logger.info("Empty entity type test passed successfully");
    }

    @Test
    void shouldThrowExceptionForNullEntityType() {
        logger.info("Testing null entity type handling");

        // When/Then: saving with null entity type should throw exception
        assertThatThrownBy(() ->
                persistenceManager.save(testUsers, null, User.class, "JSON")
        )
                .isInstanceOf(DataSerializationException.class)
                .hasMessageContaining("Entity type cannot be null or empty");

        logger.info("Null entity type test passed successfully");
    }

    @Test
    void shouldThrowExceptionForUnsupportedFormat() {
        logger.info("Testing unsupported format handling");

        // When/Then: saving with unsupported format should throw exception
        assertThatThrownBy(() ->
                persistenceManager.save(testUsers, "users", User.class, "XML")
        )
                .isInstanceOf(DataSerializationException.class)
                .hasMessageContaining("Unsupported format: XML");

        logger.info("Unsupported format test passed successfully");
    }

    @Test
    void shouldSupportJsonAndYamlFormats() {
        logger.info("Testing format support detection");

        // Then: should support JSON and YAML, but not XML
        assertThat(persistenceManager.isFormatSupported("JSON")).isTrue();
        assertThat(persistenceManager.isFormatSupported("YAML")).isTrue();
        assertThat(persistenceManager.isFormatSupported("XML")).isFalse();
        assertThat(persistenceManager.isFormatSupported("json")).isTrue(); // case insensitive
        assertThat(persistenceManager.isFormatSupported("yaml")).isTrue(); // case insensitive

        // Test getSupportedFormats method
        String[] supportedFormats = persistenceManager.getSupportedFormats();
        assertThat(supportedFormats)
                .isNotNull()
                .hasSize(2)
                .contains("JSON", "YAML");

        logger.info("Format support test passed successfully");
    }

    @Test
    void shouldHandleEmptyUsersList() throws DataSerializationException {
        logger.info("Testing empty users list handling");

        // Given: empty list
        List<User> emptyUsers = Arrays.asList();

        // When: saving and loading empty list
        persistenceManager.save(emptyUsers, "users", User.class, "JSON");
        List<User> loadedUsers = persistenceManager.load("users", User.class, "JSON");

        // Then: should handle empty list correctly
        assertThat(loadedUsers)
                .isNotNull()
                .isEmpty();

        logger.info("Empty users list test passed successfully");
    }

    @Test
    void shouldPreserveUserValidationDuringSerializationCycle() throws DataSerializationException, InvalidDataException {
        logger.info("Testing validation preservation during serialization cycle");

        // Given: users with various valid edge cases
        User userWithMinimalName = new User("A", "a@b.co", LocalDate.of(2020, 1, 1));
        User userWithLongName = new User("Very Long User Name That Is Still Valid",
                "very.long.email.address@example.organization.com",
                LocalDate.now().minusYears(2));
        List<User> edgeCaseUsers = Arrays.asList(userWithMinimalName, userWithLongName);

        // When: saving and loading these edge case users
        persistenceManager.save(edgeCaseUsers, "users", User.class, "JSON");
        List<User> loadedUsers = persistenceManager.load("users", User.class, "JSON");

        // Then: all data should be preserved exactly
        assertThat(loadedUsers)
                .hasSize(2)
                .isEqualTo(edgeCaseUsers);

        // Verify individual field preservation
        User loadedMinimal = loadedUsers.get(0);
        User loadedLong = loadedUsers.get(1);

        assertThat(loadedMinimal.getName()).isEqualTo("A");
        assertThat(loadedMinimal.getEmail()).isEqualTo("a@b.co");
        assertThat(loadedLong.getName()).isEqualTo("Very Long User Name That Is Still Valid");

        logger.info("Validation preservation test passed successfully");
    }

    @Test
    void shouldHandleSpecialCharactersInUserData() throws DataSerializationException, InvalidDataException {
        logger.info("Testing special characters handling");

        // Given: users with special characters (but still valid)
        User unicodeUser = new User("João José", "joao.jose@café.com", LocalDate.of(2022, 5, 15));
        User specialCharsUser = new User("User-Name_123", "user.name+test@example-domain.org", LocalDate.of(2021, 12, 31));
        List<User> specialUsers = Arrays.asList(unicodeUser, specialCharsUser);

        // When: saving and loading users with special characters
        persistenceManager.saveAllFormats(specialUsers, "users", User.class);

        List<User> jsonUsers = persistenceManager.load("users", User.class, "JSON");
        List<User> yamlUsers = persistenceManager.load("users", User.class, "YAML");

        // Then: special characters should be preserved in both formats
        assertThat(jsonUsers).isEqualTo(specialUsers);
        assertThat(yamlUsers).isEqualTo(specialUsers);
        assertThat(jsonUsers).isEqualTo(yamlUsers);

        logger.info("Special characters test passed successfully");
    }

    @Test
    void shouldHandleNonExistentFileLoad() {
        logger.info("Testing non-existent file load handling");

        // When/Then: loading from non-existent file should return empty list or throw exception
        assertThatCode(() -> {
            List<User> users = persistenceManager.load("nonexistent", User.class, "JSON");
            assertThat(users).isNotNull(); // Should either return empty list or throw exception
        }).doesNotThrowAnyException();

        logger.info("Non-existent file load test passed successfully");
    }

    @Test
    void shouldValidateDataIntegrityAcrossFormats() throws DataSerializationException {
        logger.info("Testing data integrity across different formats");

        // Given: complex test data with all user fields populated

        // When: save in one format, load in another
        persistenceManager.save(testUsers, "users", User.class, "JSON");
        persistenceManager.save(testUsers, "users_yaml", User.class, "YAML");

        List<User> jsonUsers = persistenceManager.load("users", User.class, "JSON");
        List<User> yamlUsers = persistenceManager.load("users_yaml", User.class, "YAML");

        // Then: data should be identical regardless of format
        assertThat(jsonUsers).hasSize(testUsers.size());
        assertThat(yamlUsers).hasSize(testUsers.size());

        for (int i = 0; i < testUsers.size(); i++) {
            User original = testUsers.get(i);
            User fromJson = jsonUsers.get(i);
            User fromYaml = yamlUsers.get(i);

            assertThat(fromJson.getName()).isEqualTo(original.getName());
            assertThat(fromJson.getEmail()).isEqualTo(original.getEmail());
            assertThat(fromJson.getRegistrationDate()).isEqualTo(original.getRegistrationDate());

            assertThat(fromYaml.getName()).isEqualTo(original.getName());
            assertThat(fromYaml.getEmail()).isEqualTo(original.getEmail());
            assertThat(fromYaml.getRegistrationDate()).isEqualTo(original.getRegistrationDate());
        }

        logger.info("Data integrity test passed successfully");
    }

    /**
     * Test helper to demonstrate what happens when trying to create invalid users
     * This test shows that invalid users cannot be created in the first place,
     * so they cannot be persisted either.
     */
    @Test
    void shouldNotAllowInvalidUsersToBeCreated() {
        logger.info("Testing that invalid users cannot be created (and thus cannot be persisted)");

        // When/Then: attempting to create invalid users should throw InvalidDataException
        assertThatThrownBy(() ->
                new User("", "invalid-email", LocalDate.now().plusDays(10))
        )
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("name: cannot be empty")
                .hasMessageContaining("email: must be a valid email address")
                .hasMessageContaining("registrationDate: cannot be in the future");

        assertThatThrownBy(() ->
                new User(null, null, null)
        )
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("name: cannot be null")
                .hasMessageContaining("email: cannot be null");

        logger.info("Invalid user creation prevention test passed successfully");
    }
}