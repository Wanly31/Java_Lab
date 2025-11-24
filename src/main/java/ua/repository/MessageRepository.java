package ua.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.model.Message;
import ua.model.User;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Thread-safe repository for managing Message objects
 */
public class MessageRepository extends GenericReppository<Message> {
    private static final Logger logger = LoggerFactory.getLogger(MessageRepository.class);

    public MessageRepository() {
        super(msg -> msg.getSender().getName() + "|" + msg.getReceiver().getName(), "Message");
    }

    public List<Message> findBySender(User sender) {
        if (sender == null) {
            logger.warn("Attempted to find messages with null sender");
            return List.of();
        }

        try {
            List<Message> results = getAll().parallelStream()
                    .filter(m -> m.getSender().equals(sender))
                    .collect(Collectors.toList());
            logger.info("Found {} messages from sender '{}'", results.size(), sender.getName());
            return results;
        } catch (Exception e) {
            logger.error("Error finding messages by sender: {}", e.getMessage(), e);
            return List.of();
        }
    }

    public List<Message> findByReceiver(User receiver) {
        if (receiver == null) {
            logger.warn("Attempted to find messages with null receiver");
            return List.of();
        }

        try {
            List<Message> results = getAll().parallelStream()
                    .filter(m -> m.getReceiver().equals(receiver))
                    .collect(Collectors.toList());
            logger.info("Found {} messages for receiver '{}'", results.size(), receiver.getName());
            return results;
        } catch (Exception e) {
            logger.error("Error finding messages by receiver: {}", e.getMessage(), e);
            return List.of();
        }
    }

    public List<Message> findBetweenUsers(User user1, User user2) {
        if (user1 == null || user2 == null) {
            logger.warn("Attempted to find messages with null users");
            return List.of();
        }

        try {
            List<Message> results = getAll().parallelStream()
                    .filter(m -> (m.getSender().equals(user1) && m.getReceiver().equals(user2)) ||
                            (m.getSender().equals(user2) && m.getReceiver().equals(user1)))
                    .collect(Collectors.toList());
            logger.info("Found {} messages between '{}' and '{}'", results.size(), user1.getName(), user2.getName());
            return results;
        } catch (Exception e) {
            logger.error("Error finding messages between users: {}", e.getMessage(), e);
            return List.of();
        }
    }

    public List<Message> findByDateRange(LocalDate from, LocalDate to) {
        if (from == null || to == null || from.isAfter(to)) {
            logger.warn("Invalid date range provided");
            return List.of();
        }

        try {
            List<Message> results = getAll().parallelStream()
                    .filter(m -> !m.getSendDate().isBefore(from) && !m.getSendDate().isAfter(to))
                    .collect(Collectors.toList());
            logger.info("Found {} messages between {} and {}", results.size(), from, to);
            return results;
        } catch (Exception e) {
            logger.error("Error finding messages by date range: {}", e.getMessage(), e);
            return List.of();
        }
    }

    public long getTotalMessages() {
        long total = getAll().size();
        logger.info("Total messages: {}", total);
        return total;
    }
}