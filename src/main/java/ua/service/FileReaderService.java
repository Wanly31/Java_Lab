package ua.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.model.*;
import ua.exceptions.InvalidDataException;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for reading various data types from files
 */
public class FileReaderService {
    private static final Logger logger = LoggerFactory.getLogger(FileReaderService.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Read users from text file
     * Format: Name;Email;YYYY-MM-DD
     */
    public List<User> readUsersFromFile(String filePath) throws InvalidDataException {
        List<User> users = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineCount = 0;

            while ((line = reader.readLine()) != null) {
                lineCount++;
                if (line.trim().isEmpty()) continue;

                try {
                    String[] parts = line.split(";");
                    if (parts.length != 3) {
                        logger.warn("Line {}: incorrect format, skipping: {}", lineCount, line);
                        continue;
                    }

                    String name = parts[0].trim();
                    String email = parts[1].trim();
                    LocalDate date = LocalDate.parse(parts[2].trim());

                    User user = new User(name, email, date);
                    users.add(user);
                    logger.debug("Loaded user: {}", name);
                } catch (Exception e) {
                    logger.error("Error parsing line {}: {}", lineCount, e.getMessage());
                }
            }

            logger.info("Successfully loaded {} users from {}", users.size(), filePath);
            return users;

        } catch (IOException e) {
            logger.error("IO error reading users from {}: {}", filePath, e.getMessage(), e);
            throw new InvalidDataException("File reading error: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Unknown error reading users from {}: {}", filePath, e.getMessage(), e);
            throw new InvalidDataException("Unknown error: " + e.getMessage(), e);
        }
    }

    /**
     * Read posts from JSON file
     */
    public List<Post> readPostsFromJsonFile(String filePath) throws InvalidDataException {
        List<Post> posts = new ArrayList<>();

        try {
            File file = new File(filePath);
            if (!file.exists()) {
                logger.warn("Posts file does not exist: {}", filePath);
                return posts;
            }

            CollectionType type = objectMapper.getTypeFactory()
                    .constructCollectionType(List.class, Post.class);
            posts = objectMapper.readValue(file, type);

            logger.info("Successfully loaded {} posts from {}", posts.size(), filePath);
            return posts;

        } catch (IOException e) {
            logger.error("IO error reading posts from {}: {}", filePath, e.getMessage(), e);
            throw new InvalidDataException("File reading error: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Error reading posts from {}: {}", filePath, e.getMessage(), e);
            throw new InvalidDataException("Error: " + e.getMessage(), e);
        }
    }

    /**
     * Read comments from JSON file
     */
    public List<Comment> readCommentsFromJsonFile(String filePath) throws InvalidDataException {
        List<Comment> comments = new ArrayList<>();

        try {
            File file = new File(filePath);
            if (!file.exists()) {
                logger.warn("Comments file does not exist: {}", filePath);
                return comments;
            }

            CollectionType type = objectMapper.getTypeFactory()
                    .constructCollectionType(List.class, Comment.class);
            comments = objectMapper.readValue(file, type);

            logger.info("Successfully loaded {} comments from {}", comments.size(), filePath);
            return comments;

        } catch (IOException e) {
            logger.error("IO error reading comments from {}: {}", filePath, e.getMessage(), e);
            throw new InvalidDataException("File reading error: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Error reading comments from {}: {}", filePath, e.getMessage(), e);
            throw new InvalidDataException("Error: " + e.getMessage(), e);
        }
    }

    /**
     * Read messages from text file
     * Format: SenderName;ReceiverName;Content;YYYY-MM-DD
     */
    public List<Message> readMessagesFromFile(String filePath) throws InvalidDataException {
        List<Message> messages = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineCount = 0;

            while ((line = reader.readLine()) != null) {
                lineCount++;
                if (line.trim().isEmpty()) continue;

                try {
                    String[] parts = line.split(";", 4);
                    if (parts.length < 4) {
                        logger.warn("Line {}: incorrect format, skipping: {}", lineCount, line);
                        continue;
                    }

                    String senderName = parts[0].trim();
                    String receiverName = parts[1].trim();
                    String content = parts[2].trim();
                    LocalDate date = LocalDate.parse(parts[3].trim());

                    User sender = new User(senderName, senderName.toLowerCase() + "@mail.com", date);
                    User receiver = new User(receiverName, receiverName.toLowerCase() + "@mail.com", date);

                    Message message = new Message(sender, receiver, content, date);
                    messages.add(message);
                    logger.debug("Loaded message from {} to {}", senderName, receiverName);
                } catch (Exception e) {
                    logger.error("Error parsing message line {}: {}", lineCount, e.getMessage());
                }
            }

            logger.info("Successfully loaded {} messages from {}", messages.size(), filePath);
            return messages;

        } catch (IOException e) {
            logger.error("IO error reading messages from {}: {}", filePath, e.getMessage(), e);
            throw new InvalidDataException("File reading error: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Unknown error reading messages from {}: {}", filePath, e.getMessage(), e);
            throw new InvalidDataException("Unknown error: " + e.getMessage(), e);
        }
    }

    /**
     * Read friend requests from text file
     * Format: SenderName;ReceiverName;Content;YYYY-MM-DD
     */
    public List<FriendRequest> readFriendRequestsFromFile(String filePath) throws InvalidDataException {
        List<FriendRequest> requests = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineCount = 0;

            while ((line = reader.readLine()) != null) {
                lineCount++;
                if (line.trim().isEmpty()) continue;

                try {
                    String[] parts = line.split(";", 4);
                    if (parts.length < 4) {
                        logger.warn("Line {}: incorrect format, skipping: {}", lineCount, line);
                        continue;
                    }

                    String senderName = parts[0].trim();
                    String receiverName = parts[1].trim();
                    String content = parts[2].trim();
                    LocalDate date = LocalDate.parse(parts[3].trim());

                    User sender = new User(senderName, senderName.toLowerCase() + "@mail.com", date);
                    User receiver = new User(receiverName, receiverName.toLowerCase() + "@mail.com", date);

                    FriendRequest request = new FriendRequest(sender, receiver, date, content);
                    requests.add(request);
                    logger.debug("Loaded friend request from {} to {}", senderName, receiverName);
                } catch (Exception e) {
                    logger.error("Error parsing friend request line {}: {}", lineCount, e.getMessage());
                }
            }

            logger.info("Successfully loaded {} friend requests from {}", requests.size(), filePath);
            return requests;

        } catch (IOException e) {
            logger.error("IO error reading friend requests from {}: {}", filePath, e.getMessage(), e);
            throw new InvalidDataException("File reading error: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Unknown error reading friend requests from {}: {}", filePath, e.getMessage(), e);
            throw new InvalidDataException("Unknown error: " + e.getMessage(), e);
        }
    }
}