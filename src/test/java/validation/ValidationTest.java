package validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.exceptions.InvalidDataException;
import ua.model.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@DisplayName("Comprehensive Validation Tests for All Domain Models")
class ValidationTest {

    private static final Logger logger = LoggerFactory.getLogger(ValidationTest.class);

    @Nested
    @DisplayName("User Validation Tests")
    class UserValidationTest {

        @Test
        @DisplayName("Should create User with valid data")
        void testCreateUserWithValidData() throws InvalidDataException {
            logger.info("Testing User creation with valid data");

            // Test various valid scenarios
            User user1 = new User("john_doe", "john@example.com", LocalDate.of(2023, 1, 15));
            User user2 = new User("A", "a@b.co", LocalDate.of(1900, 1, 1)); // Edge case
            User user3 = new User("José María", "josé.maría@café.com", LocalDate.now().minusDays(100)); // Unicode
            User user4 = new User("Very Long User Name That Is Still Valid",
                    "very.long.email.address@example.organization.com",
                    LocalDate.now().minusYears(2));

            assertThat(user1.getName()).isEqualTo("john_doe");
            assertThat(user1.getEmail()).isEqualTo("john@example.com");
            assertThat(user1.getRegistrationDate()).isEqualTo(LocalDate.of(2023, 1, 15));

            assertThat(user2.getName()).isEqualTo("A");
            assertThat(user3.getName()).isEqualTo("José María");
            assertThat(user4.getName()).isEqualTo("Very Long User Name That Is Still Valid");

            logger.info("User creation with valid data test passed");
        }

        @Test
        @DisplayName("Should throw InvalidDataException with multiple errors for User")
        void testCreateUserWithMultipleInvalidData() {
            logger.info("Testing User creation with multiple invalid data");

            InvalidDataException exception = assertThrows(InvalidDataException.class, () ->
                    new User("", "invalid-email", LocalDate.now().plusDays(10))
            );

            List<String> errors = exception.getValidationErrors();
            assertThat(errors).hasSize(3);
            assertThat(exception.getMessage())
                    .contains("name: cannot be empty")
                    .contains("email: must be a valid email address")
                    .contains("registrationDate: cannot be in the future");

            logger.info("User multiple validation errors test passed: {}", exception.getMessage());
        }

        @ParameterizedTest
        @MethodSource("invalidUserDataProvider")
        @DisplayName("Should reject invalid User data with specific errors")
        void testCreateUserWithInvalidData(String name, String email, LocalDate date, String expectedError) {
            logger.debug("Testing User creation with invalid data: name='{}', email='{}', date='{}'", name, email, date);

            InvalidDataException exception = assertThrows(InvalidDataException.class, () ->
                    new User(name, email, date)
            );

            assertThat(exception.getMessage()).contains(expectedError);
            logger.debug("Expected error found: {}", expectedError);
        }

        @Test
        @DisplayName("Should validate User setters correctly")
        void testUserSetterValidation() throws InvalidDataException {
            logger.info("Testing User setter validation");

            User user = new User("original", "original@example.com", LocalDate.now().minusDays(30));

            // Valid updates should work
            assertDoesNotThrow(() -> user.setName("updated_name"));
            assertThat(user.getName()).isEqualTo("updated_name");

            assertDoesNotThrow(() -> user.setEmail("updated@example.com"));
            assertThat(user.getEmail()).isEqualTo("updated@example.com");

            assertDoesNotThrow(() -> user.setRegistrationDate(LocalDate.of(2020, 1, 1)));
            assertThat(user.getRegistrationDate()).isEqualTo(LocalDate.of(2020, 1, 1));

            // Invalid updates should throw exceptions
            InvalidDataException nameException = assertThrows(InvalidDataException.class, () ->
                    user.setName("")
            );
            assertThat(nameException.getMessage()).contains("name: cannot be empty");

            InvalidDataException emailException = assertThrows(InvalidDataException.class, () ->
                    user.setEmail("invalid")
            );
            assertThat(emailException.getMessage()).contains("email: must be a valid email address");

            InvalidDataException dateException = assertThrows(InvalidDataException.class, () ->
                    user.setRegistrationDate(LocalDate.now().plusDays(1))
            );
            assertThat(dateException.getMessage()).contains("registrationDate: cannot be in the future");

            logger.info("User setter validation test passed");
        }

        static Stream<Arguments> invalidUserDataProvider() {
            LocalDate today = LocalDate.now();
            return Stream.of(
                    Arguments.of(null, "test@example.com", today, "name: cannot be null"),
                    Arguments.of("", "test@example.com", today, "name: cannot be empty"),
                    Arguments.of("   ", "test@example.com", today, "name: cannot be empty"),
                    Arguments.of("a".repeat(101), "test@example.com", today, "name: cannot be longer than 100 characters"),
                    Arguments.of("valid", null, today, "email: cannot be null"),
                    Arguments.of("valid", "", today, "email: cannot be empty"),
                    Arguments.of("valid", "invalid", today, "email: must be a valid email address"),
                    Arguments.of("valid", "a".repeat(250) + "@example.com", today, "email: cannot be longer than 255 characters"),
                    Arguments.of("valid", "test@example.com", today.plusDays(1), "registrationDate: cannot be in the future")
            );
        }
    }

    @Nested
    @DisplayName("Post Validation Tests")
    class PostValidationTest {

        private User validAuthor;

        PostValidationTest() throws InvalidDataException {
            validAuthor = new User("author", "author@example.com", LocalDate.now().minusDays(10));
        }

        @Test
        @DisplayName("Should create Post with valid data")
        void testCreatePostWithValidData() throws InvalidDataException {
            logger.info("Testing Post creation with valid data");

            Post post1 = new Post(validAuthor, "Hello World!", LocalDate.of(2023, 6, 15));
            Post post2 = new Post(validAuthor, "X", LocalDate.now().minusDays(1)); // Minimal content
            Post post3 = new Post(validAuthor, "A".repeat(4999), LocalDate.now().minusDays(2)); // Max content

            assertThat(post1.getAuthor()).isEqualTo(validAuthor);
            assertThat(post1.getContent()).isEqualTo("Hello World!");
            assertThat(post1.getDate()).isEqualTo(LocalDate.of(2023, 6, 15));

            assertThat(post2.getContent()).isEqualTo("X");
            assertThat(post3.getContent()).hasSize(4999);

            logger.info("Post creation with valid data test passed");
        }

        @Test
        @DisplayName("Should throw InvalidDataException with multiple errors for Post")
        void testCreatePostWithMultipleInvalidData() {
            logger.info("Testing Post creation with multiple invalid data");

            InvalidDataException exception = assertThrows(InvalidDataException.class, () ->
                    new Post(null, "", LocalDate.now().plusDays(5))
            );

            List<String> errors = exception.getValidationErrors();
            assertThat(errors).hasSize(3);
            assertThat(exception.getMessage())
                    .contains("author: cannot be null")
                    .contains("content: cannot be empty")
                    .contains("date: cannot be in the future");

            logger.info("Post multiple validation errors test passed: {}", exception.getMessage());
        }

        @Test
        @DisplayName("Should validate Post setters correctly")
        void testPostSetterValidation() throws InvalidDataException {
            logger.info("Testing Post setter validation");

            User newAuthor = new User("new_author", "new@example.com", LocalDate.now().minusDays(20));
            Post post = new Post(validAuthor, "Original content", LocalDate.now().minusDays(1));

            // Valid updates
            assertDoesNotThrow(() -> post.setAuthor(newAuthor));
            assertThat(post.getAuthor()).isEqualTo(newAuthor);

            assertDoesNotThrow(() -> post.setContent("Updated content"));
            assertThat(post.getContent()).isEqualTo("Updated content");

            // Invalid updates
            InvalidDataException authorException = assertThrows(InvalidDataException.class, () ->
                    post.setAuthor(null)
            );
            assertThat(authorException.getMessage()).contains("author: cannot be null");

            InvalidDataException contentException = assertThrows(InvalidDataException.class, () ->
                    post.setContent("")
            );
            assertThat(contentException.getMessage()).contains("content: cannot be empty");

            InvalidDataException longContentException = assertThrows(InvalidDataException.class, () ->
                    post.setContent("A".repeat(5001))
            );
            assertThat(longContentException.getMessage()).contains("content: cannot be longer than 5000 characters");

            logger.info("Post setter validation test passed");
        }
    }

    @Nested
    @DisplayName("Message Validation Tests")
    class MessageValidationTest {

        private User sender;
        private User receiver;

        MessageValidationTest() throws InvalidDataException {
            sender = new User("sender", "sender@example.com", LocalDate.now().minusDays(10));
            receiver = new User("receiver", "receiver@example.com", LocalDate.now().minusDays(5));
        }

        @Test
        @DisplayName("Should create Message with valid data")
        void testCreateMessageWithValidData() throws InvalidDataException {
            logger.info("Testing Message creation with valid data");

            Message message = new Message(sender, receiver, "Hello there!", LocalDate.now().minusDays(1));

            assertThat(message.getSender()).isEqualTo(sender);
            assertThat(message.getReceiver()).isEqualTo(receiver);
            assertThat(message.getContent()).isEqualTo("Hello there!");
            assertThat(message.getSendDate()).isEqualTo(LocalDate.now().minusDays(1));

            logger.info("Message creation with valid data test passed");
        }

        @Test
        @DisplayName("Should throw InvalidDataException with multiple errors for Message")
        void testCreateMessageWithMultipleInvalidData() {
            logger.info("Testing Message creation with multiple invalid data");

            InvalidDataException exception = assertThrows(InvalidDataException.class, () ->
                    new Message(null, null, "", LocalDate.now().plusDays(1))
            );

            List<String> errors = exception.getValidationErrors();
            assertThat(errors).hasSize(4);
            assertThat(exception.getMessage())
                    .contains("sender: cannot be null")
                    .contains("receiver: cannot be null")
                    .contains("content: cannot be empty")
                    .contains("sendDate: cannot be in the future");

            logger.info("Message multiple validation errors test passed: {}", exception.getMessage());
        }

        @Test
        @DisplayName("Should reject self-message")
        void testCreateSelfMessage() {
            logger.info("Testing Message creation with same sender and receiver");

            InvalidDataException exception = assertThrows(InvalidDataException.class, () ->
                    new Message(sender, sender, "Talking to myself", LocalDate.now().minusDays(1))
            );

            assertThat(exception.getMessage()).contains("sender and receiver cannot be the same user");

            logger.info("Self-message rejection test passed: {}", exception.getMessage());
        }

        @Test
        @DisplayName("Should validate Message setters correctly")
        void testMessageSetterValidation() throws InvalidDataException {
            logger.info("Testing Message setter validation");

            Message message = new Message(sender, receiver, "Original message", LocalDate.now().minusDays(2));
            User newUser = new User("new_user", "new@example.com", LocalDate.now().minusDays(15));

            // Valid updates
            assertDoesNotThrow(() -> message.setContent("Updated message"));
            assertThat(message.getContent()).isEqualTo("Updated message");

            assertDoesNotThrow(() -> message.setSender(newUser));
            assertThat(message.getSender()).isEqualTo(newUser);

            // Invalid updates
            InvalidDataException sameUserException = assertThrows(InvalidDataException.class, () ->
                    message.setReceiver(newUser) // Same as current sender
            );
            assertThat(sameUserException.getMessage()).contains("receiver cannot be the same as sender");

            logger.info("Message setter validation test passed");
        }
    }

    @Nested
    @DisplayName("FriendRequest Validation Tests")
    class FriendRequestValidationTest {

        private User sender;
        private User receiver;

        FriendRequestValidationTest() throws InvalidDataException {
            sender = new User("friend_sender", "sender@example.com", LocalDate.now().minusDays(20));
            receiver = new User("friend_receiver", "receiver@example.com", LocalDate.now().minusDays(15));
        }

        @Test
        @DisplayName("Should create FriendRequest with valid data")
        void testCreateFriendRequestWithValidData() throws InvalidDataException {
            logger.info("Testing FriendRequest creation with valid data");

            FriendRequest request = new FriendRequest(sender, receiver, LocalDate.now().minusDays(1), "Let's be friends!");

            assertThat(request.getSender()).isEqualTo(sender);
            assertThat(request.getReceiver()).isEqualTo(receiver);
            assertThat(request.getSendDate()).isEqualTo(LocalDate.now().minusDays(1));
            assertThat(request.getContent()).isEqualTo("Let's be friends!");

            logger.info("FriendRequest creation with valid data test passed");
        }

        @Test
        @DisplayName("Should throw InvalidDataException with multiple errors for FriendRequest")
        void testCreateFriendRequestWithMultipleInvalidData() {
            logger.info("Testing FriendRequest creation with multiple invalid data");

            InvalidDataException exception = assertThrows(InvalidDataException.class, () ->
                    new FriendRequest(null, null, null, "")
            );

            List<String> errors = exception.getValidationErrors();
            assertThat(errors).hasSize(4);
            assertThat(exception.getMessage())
                    .contains("sender: cannot be null")
                    .contains("receiver: cannot be null")
                    .contains("sendDate: cannot be null")
                    .contains("content: cannot be empty");

            logger.info("FriendRequest multiple validation errors test passed: {}", exception.getMessage());
        }

        @Test
        @DisplayName("Should reject self-friend request")
        void testCreateSelfFriendRequest() {
            logger.info("Testing FriendRequest creation with same sender and receiver");

            InvalidDataException exception = assertThrows(InvalidDataException.class, () ->
                    new FriendRequest(sender, sender, LocalDate.now().minusDays(1), "Friend myself?")
            );

            assertThat(exception.getMessage()).contains("sender and receiver cannot be the same user");

            logger.info("Self-friend request rejection test passed: {}", exception.getMessage());
        }

        @Test
        @DisplayName("Should validate FriendRequest setters correctly")
        void testFriendRequestSetterValidation() throws InvalidDataException {
            logger.info("Testing FriendRequest setter validation");

            FriendRequest request = new FriendRequest(sender, receiver, LocalDate.now().minusDays(3), "Original request");
            User newUser = new User("new_friend", "new_friend@example.com", LocalDate.now().minusDays(25));

            // Valid updates
            assertDoesNotThrow(() -> request.setContent("Updated request message"));
            assertThat(request.getContent()).isEqualTo("Updated request message");

            assertDoesNotThrow(() -> request.setSender(newUser));
            assertThat(request.getSender()).isEqualTo(newUser);

            // Invalid updates
            InvalidDataException nullDateException = assertThrows(InvalidDataException.class, () ->
                    request.setSendDate(null)
            );
            assertThat(nullDateException.getMessage()).contains("sendDate: cannot be null");

            InvalidDataException sameUserException = assertThrows(InvalidDataException.class, () ->
                    request.setReceiver(newUser) // Same as current sender
            );
            assertThat(sameUserException.getMessage()).contains("receiver cannot be the same as sender");

            logger.info("FriendRequest setter validation test passed");
        }
    }

    @Nested
    @DisplayName("Comment Validation Tests")
    class CommentValidationTest {

        private User commentUser;

        CommentValidationTest() throws InvalidDataException {
            commentUser = new User("commenter", "commenter@example.com", LocalDate.now().minusDays(10));
        }

        @Test
        @DisplayName("Should create Comment with valid data")
        void testCreateCommentWithValidData() throws InvalidDataException {
            logger.info("Testing Comment creation with valid data");

            Comment comment = new Comment("post-123", commentUser, "Great post!", LocalDate.now().minusDays(1));

            assertThat(comment.getPostId()).isEqualTo("post-123");
            assertThat(comment.getUser()).isEqualTo(commentUser);
            assertThat(comment.getContent()).isEqualTo("Great post!");
            assertThat(comment.getCommentDate()).isEqualTo(LocalDate.now().minusDays(1));

            logger.info("Comment creation with valid data test passed");
        }

        @Test
        @DisplayName("Should throw InvalidDataException with multiple errors for Comment")
        void testCreateCommentWithMultipleInvalidData() {
            logger.info("Testing Comment creation with multiple invalid data");

            InvalidDataException exception = assertThrows(InvalidDataException.class, () ->
                    new Comment("", null, "", LocalDate.now().plusDays(2))
            );

            List<String> errors = exception.getValidationErrors();
            assertThat(errors).hasSize(4);
            assertThat(exception.getMessage())
                    .contains("postId: cannot be empty")
                    .contains("user: cannot be null")
                    .contains("content: cannot be empty")
                    .contains("commentDate: cannot be in the future");

            logger.info("Comment multiple validation errors test passed: {}", exception.getMessage());
        }

        @Test
        @DisplayName("Should validate Comment setters correctly")
        void testCommentSetterValidation() throws InvalidDataException {
            logger.info("Testing Comment setter validation");

            Comment comment = new Comment("post-1", commentUser, "Original comment", LocalDate.now().minusDays(2));
            User newUser = new User("new_commenter", "new_commenter@example.com", LocalDate.now().minusDays(15));

            // Valid updates
            assertDoesNotThrow(() -> comment.setPostId("post-2"));
            assertThat(comment.getPostId()).isEqualTo("post-2");

            assertDoesNotThrow(() -> comment.setUser(newUser));
            assertThat(comment.getUser()).isEqualTo(newUser);

            assertDoesNotThrow(() -> comment.setContent("Updated comment"));
            assertThat(comment.getContent()).isEqualTo("Updated comment");

            // Invalid updates
            InvalidDataException postIdException = assertThrows(InvalidDataException.class, () ->
                    comment.setPostId("")
            );
            assertThat(postIdException.getMessage()).contains("postId: cannot be empty");

            InvalidDataException userException = assertThrows(InvalidDataException.class, () ->
                    comment.setUser(null)
            );
            assertThat(userException.getMessage()).contains("user: cannot be null");

            InvalidDataException contentException = assertThrows(InvalidDataException.class, () ->
                    comment.setContent("")
            );
            assertThat(contentException.getMessage()).contains("content: cannot be empty");

            logger.info("Comment setter validation test passed");
        }
    }

    @Nested
    @DisplayName("Cross-Model Validation Tests")
    class CrossModelValidationTest {

        @Test
        @DisplayName("Should handle complex validation scenarios across all models")
        void testComplexValidationScenarios() throws InvalidDataException {
            logger.info("Testing complex validation scenarios across all models");

            // Create valid base objects
            User user1 = new User("user1", "user1@example.com", LocalDate.of(2023, 1, 15));
            User user2 = new User("user2", "user2@example.com", LocalDate.of(2023, 2, 20));

            Post post = new Post(user1, "Interesting post about validation", LocalDate.of(2023, 6, 10));
            Message message = new Message(user1, user2, "Hey, check out my post!", LocalDate.of(2023, 6, 11));
            FriendRequest request = new FriendRequest(user2, user1, LocalDate.of(2023, 6, 5), "Let's connect!");
            Comment comment = new Comment("post-validation-test", user2, "Great explanation!", LocalDate.of(2023, 6, 12));

            // Verify all objects are valid
            assertThat(user1.getName()).isEqualTo("user1");
            assertThat(post.getAuthor()).isEqualTo(user1);
            assertThat(message.getSender()).isEqualTo(user1);
            assertThat(message.getReceiver()).isEqualTo(user2);
            assertThat(request.getSender()).isEqualTo(user2);
            assertThat(comment.getUser()).isEqualTo(user2);

            logger.info("Complex validation scenarios test passed");
        }

        @Test
        @DisplayName("Should preserve validation through object modifications")
        void testValidationPreservationThroughModifications() throws InvalidDataException {
            logger.info("Testing validation preservation through object modifications");

            User user = new User("mutable_user", "mutable@example.com", LocalDate.of(2023, 1, 1));
            Post post = new Post(user, "Original content", LocalDate.of(2023, 6, 1));

            // Modify objects while maintaining validity
            user.setName("updated_user");
            user.setEmail("updated@example.com");
            post.setContent("Updated content with more details");

            // Verify modifications are preserved and valid
            assertThat(user.getName()).isEqualTo("updated_user");
            assertThat(user.getEmail()).isEqualTo("updated@example.com");
            assertThat(post.getContent()).isEqualTo("Updated content with more details");
            assertThat(post.getAuthor()).isEqualTo(user); // Reference should be maintained

            logger.info("Validation preservation through modifications test passed");
        }

        @Test
        @DisplayName("Should handle edge case valid data across all models")
        void testEdgeCaseValidDataAcrossAllModels() throws InvalidDataException {
            logger.info("Testing edge case valid data across all models");

            // Edge case valid data
            User minimalUser = new User("A", "a@b.co", LocalDate.of(1900, 1, 1));
            User maximalUser = new User("Very Long User Name With Many Characters But Still Valid",
                    "very.long.email.address.with.many.dots@sub.domain.example.organization.com",
                    LocalDate.of(2000, 12, 31));

            Post minimalPost = new Post(minimalUser, "X", LocalDate.of(1900, 1, 2));
            Post maximalPost = new Post(maximalUser, "A".repeat(4999), LocalDate.now().minusDays(1));

            Message minimalMessage = new Message(minimalUser, maximalUser, "Hi", LocalDate.of(1900, 1, 3));
            Comment minimalComment = new Comment("1", minimalUser, "OK", LocalDate.of(1900, 1, 4));

            // All should be valid
            assertThat(minimalUser.getName()).hasSize(1);
            assertThat(maximalUser.getName()).hasSizeGreaterThan(50);
            assertThat(minimalPost.getContent()).hasSize(1);
            assertThat(maximalPost.getContent()).hasSize(4999);
            assertThat(minimalMessage.getContent()).hasSize(2);
            assertThat(minimalComment.getContent()).hasSize(2);

            logger.info("Edge case valid data test passed");
        }
    }
}