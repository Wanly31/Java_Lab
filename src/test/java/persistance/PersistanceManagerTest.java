package persistance;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ua.config.AppConfig;
import ua.model.User;
import ua.exceptions.DataSerializationException;
import ua.persistance.PersistenceManager;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import static org.assertj.core.api.Assertions.*;

class PersistenceManagerTest {

    @TempDir
    Path tempDir;

    private PersistenceManager persistenceManager;
    private List<User> testUsers;

    @BeforeEach
    void setUp() {
        Properties props = new Properties();
        props.setProperty("data.json.users", tempDir.resolve("test-users.json").toString());
        props.setProperty("data.yaml.users", tempDir.resolve("test-users.yaml").toString());
        props.setProperty("test.data.user.count", "3");

        AppConfig config = new AppConfig(props);
        persistenceManager = new PersistenceManager(config);

        testUsers = Arrays.asList(
                new User("alice", "alice@example.com", LocalDate.of(2023, 1, 15)),
                new User("bob", "bob@test.org", LocalDate.of(2023, 6, 20)),
                new User("charlie", "charlie@demo.net", LocalDate.of(2023, 12, 5))
        );
    }

    @Test
    void shouldSaveAndLoadUsersInJsonFormat() throws DataSerializationException {
        persistenceManager.save(testUsers, "users", User.class, "JSON");
        List<User> loadedUsers = persistenceManager.load("users", User.class, "JSON");
        assertThat(loadedUsers).isEqualTo(testUsers);
    }

    @Test
    void shouldSaveAndLoadUsersInYamlFormat() throws DataSerializationException {
        persistenceManager.save(testUsers, "users", User.class, "YAML");
        List<User> loadedUsers = persistenceManager.load("users", User.class, "YAML");
        assertThat(loadedUsers).isEqualTo(testUsers);
    }

    @Test
    void shouldThrowExceptionForNullItemsList() {
        assertThatThrownBy(() ->
                persistenceManager.save(null, "users", User.class, "JSON")
        )
                .isInstanceOf(DataSerializationException.class)
                .hasMessageContaining("Items list cannot be null");
    }

    @Test
    void shouldThrowExceptionForUnsupportedFormat() {
        assertThatThrownBy(() ->
                persistenceManager.save(testUsers, "users", User.class, "XML")
        )
                .isInstanceOf(DataSerializationException.class)
                .hasMessageContaining("Unsupported format: XML");
    }

    @Test
    void shouldSupportJsonAndYamlFormats() {
        assertThat(persistenceManager.isFormatSupported("JSON")).isTrue();
        assertThat(persistenceManager.isFormatSupported("YAML")).isTrue();
        assertThat(persistenceManager.isFormatSupported("XML")).isFalse();
    }
}