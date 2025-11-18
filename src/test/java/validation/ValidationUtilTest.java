package validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.exceptions.InvalidDataException;
import ua.util.ValidationUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@DisplayName("ValidationUtils Tests")
class ValidationUtilsTest {

    private static final Logger logger = LoggerFactory.getLogger(ValidationUtilsTest.class);

    @Test
    @DisplayName("Should validate valid names without errors")
    void testValidateValidNames() {
        logger.info("Testing valid name validation");

        List<String> errors = new ArrayList<>();

        ValidationUtils.validateName("John Doe", errors);
        ValidationUtils.validateName("A", errors);
        ValidationUtils.validateName("José María", errors);
        ValidationUtils.validateName("User_123", errors);
        ValidationUtils.validateName("a".repeat(100), errors); // Max length

        assertThat(errors).isEmpty();
        logger.info("Valid name validation test passed");
    }

    @ParameterizedTest
    @MethodSource("invalidNameProvider")
    @DisplayName("Should detect invalid names")
    void testValidateInvalidNames(String name, String expectedError) {
        logger.debug("Testing invalid name: '{}'", name);

        List<String> errors = new ArrayList<>();
        ValidationUtils.validateName(name, errors);

        assertThat(errors).hasSize(1);
        assertThat(errors.get(0)).contains(expectedError);
        logger.debug("Expected error found: {}", expectedError);
    }

    @Test
    @DisplayName("Should validate valid emails without errors")
    void testValidateValidEmails() {
        logger.info("Testing valid email validation");

        List<String> errors = new ArrayList<>();

        ValidationUtils.validateEmail("test@example.com", errors);
        ValidationUtils.validateEmail("a@b.co", errors);
        ValidationUtils.validateEmail("user.name+tag@domain.org", errors);
        ValidationUtils.validateEmail("very.long.email@sub.domain.example.com", errors);

        assertThat(errors).isEmpty();
        logger.info("Valid email validation test passed");
    }

    @ParameterizedTest
    @MethodSource("invalidEmailProvider")
    @DisplayName("Should detect invalid emails")
    void testValidateInvalidEmails(String email, String expectedError) {
        logger.debug("Testing invalid email: '{}'", email);

        List<String> errors = new ArrayList<>();
        ValidationUtils.validateEmail(email, errors);

        assertThat(errors).hasSize(1);
        assertThat(errors.get(0)).contains(expectedError);
        logger.debug("Expected error found: {}", expectedError);
    }

    @Test
    @DisplayName("Should validate content correctly")
    void testValidateContent() {
        logger.info("Testing content validation");

        List<String> errors = new ArrayList<>();

        // Valid content
        ValidationUtils.validateContent("Valid content", errors, "content");
        ValidationUtils.validateContent("X", errors, "content");
        ValidationUtils.validateContent("A".repeat(5000), errors, "content"); // Max length

        assertThat(errors).isEmpty();

        // Invalid content
        ValidationUtils.validateContent(null, errors, "content");
        ValidationUtils.validateContent("", errors, "content");
        ValidationUtils.validateContent("   ", errors, "content");
        ValidationUtils.validateContent("A".repeat(5001), errors, "content"); // Too long

        assertThat(errors).hasSize(4);
        assertThat(errors.get(0)).contains("content: cannot be null");
        assertThat(errors.get(1)).contains("content: cannot be empty");
        assertThat(errors.get(2)).contains("content: cannot be empty");
        assertThat(errors.get(3)).contains("content: cannot be longer than 5000 characters");

        logger.info("Content validation test passed");
    }

    @Test
    @DisplayName("Should validate dates correctly")
    void testValidateDate() {
        logger.info("Testing date validation");

        List<String> errors = new ArrayList<>();

        // Valid dates
        ValidationUtils.validateDate(LocalDate.now(), errors, "date");
        ValidationUtils.validateDate(LocalDate.of(1900, 1, 1), errors, "date");
        ValidationUtils.validateDate(LocalDate.now().minusDays(1), errors, "date");
        ValidationUtils.validateDate(null, errors, "date"); // null is allowed for optional dates

        assertThat(errors).isEmpty();

        // Invalid dates
        ValidationUtils.validateDate(LocalDate.now().plusDays(1), errors, "date");
        ValidationUtils.validateDate(LocalDate.now().plusYears(1), errors, "date");

        assertThat(errors).hasSize(2);
        assertThat(errors.get(0)).contains("date: cannot be in the future");
        assertThat(errors.get(1)).contains("date: cannot be in the future");

        logger.info("Date validation test passed");
    }

    @Test
    @DisplayName("Should validate and throw with collected errors")
    void testValidateAndThrow() {
        logger.info("Testing validateAndThrow functionality");

        List<String> emptyErrors = new ArrayList<>();

        // No errors should not throw
        assertDoesNotThrow(() ->
                ValidationUtils.validateAndThrow(emptyErrors, "Test")
        );

        // Multiple errors should be collected and thrown
        List<String> multipleErrors = List.of(
                "name: cannot be empty",
                "email: must be valid",
                "date: cannot be future"
        );

        InvalidDataException exception = assertThrows(InvalidDataException.class, () ->
                ValidationUtils.validateAndThrow(multipleErrors, "Test")
        );

        assertThat(exception.getValidationErrors()).hasSize(3);
        assertThat(exception.getMessage()).contains("name: cannot be empty");
        assertThat(exception.getMessage()).contains("email: must be valid");
        assertThat(exception.getMessage()).contains("date: cannot be future");

        logger.info("validateAndThrow test passed: {}", exception.getMessage());
    }

    static Stream<Arguments> invalidNameProvider() {
        return Stream.of(
                Arguments.of(null, "name: cannot be null"),
                Arguments.of("", "name: cannot be empty"),
                Arguments.of("   ", "name: cannot be empty"),
                Arguments.of("a".repeat(101), "name: cannot be longer than 100 characters")
        );
    }

    static Stream<Arguments> invalidEmailProvider() {
        return Stream.of(
                Arguments.of(null, "email: cannot be null"),
                Arguments.of("", "email: cannot be empty"),
                Arguments.of("   ", "email: cannot be empty"),
                Arguments.of("invalid", "email: must be a valid email address"),
                Arguments.of("@example.com", "email: must be a valid email address"),
                Arguments.of("user@", "email: must be a valid email address"),
                Arguments.of("a".repeat(250) + "@example.com", "email: cannot be longer than 255 characters")
        );
    }
}