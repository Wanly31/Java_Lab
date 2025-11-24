package ua.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.model.FriendRequest;
import ua.model.User;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Thread-safe repository for managing FriendRequest objects
 */
public class FriendRequestRepository extends GenericReppository<FriendRequest> {
    private static final Logger logger = LoggerFactory.getLogger(FriendRequestRepository.class);

    public FriendRequestRepository() {
        super(req -> req.getSender().getName() + ">" + req.getReceiver().getName(), "FriendRequest");
    }

    public List<FriendRequest> findBySender(User sender) {
        if (sender == null) {
            logger.warn("Attempted to find friend requests with null sender");
            return List.of();
        }

        try {
            List<FriendRequest> results = getAll().parallelStream()
                    .filter(r -> r.getSender().equals(sender))
                    .collect(Collectors.toList());
            logger.info("Found {} friend requests from sender '{}'", results.size(), sender.getName());
            return results;
        } catch (Exception e) {
            logger.error("Error finding friend requests by sender: {}", e.getMessage(), e);
            return List.of();
        }
    }

    public List<FriendRequest> findByReceiver(User receiver) {
        if (receiver == null) {
            logger.warn("Attempted to find friend requests with null receiver");
            return List.of();
        }

        try {
            List<FriendRequest> results = getAll().parallelStream()
                    .filter(r -> r.getReceiver().equals(receiver))
                    .collect(Collectors.toList());
            logger.info("Found {} friend requests for receiver '{}'", results.size(), receiver.getName());
            return results;
        } catch (Exception e) {
            logger.error("Error finding friend requests by receiver: {}", e.getMessage(), e);
            return List.of();
        }
    }

    public List<FriendRequest> findByDateRange(LocalDate from, LocalDate to) {
        if (from == null || to == null || from.isAfter(to)) {
            logger.warn("Invalid date range provided");
            return List.of();
        }

        try {
            List<FriendRequest> results = getAll().parallelStream()
                    .filter(r -> !r.getSendDate().isBefore(from) && !r.getSendDate().isAfter(to))
                    .collect(Collectors.toList());
            logger.info("Found {} friend requests between {} and {}", results.size(), from, to);
            return results;
        } catch (Exception e) {
            logger.error("Error finding friend requests by date range: {}", e.getMessage(), e);
            return List.of();
        }
    }

    public Map<User, List<FriendRequest>> groupByReceiver() {
        try {
            Map<User, List<FriendRequest>> grouped = getAll().parallelStream()
                    .collect(Collectors.groupingByConcurrent(
                            FriendRequest::getReceiver,
                            ConcurrentHashMap::new,
                            Collectors.toList()
                    ));
            logger.info("Grouped friend requests by receiver: {} users", grouped.size());
            return grouped;
        } catch (Exception e) {
            logger.error("Error grouping friend requests: {}", e.getMessage(), e);
            return new ConcurrentHashMap<>();
        }
    }

    public List<FriendRequest> findActiveBetweenUsers(User user1, User user2) {
        if (user1 == null || user2 == null) {
            logger.warn("Attempted to find friend requests between null users");
            return List.of();
        }

        try {
            LocalDate thirtyDaysAgo = LocalDate.now().minusDays(30);
            List<FriendRequest> results = getAll().parallelStream()
                    .filter(r -> ((r.getSender().equals(user1) && r.getReceiver().equals(user2)) ||
                            (r.getSender().equals(user2) && r.getReceiver().equals(user1))) &&
                            !r.getSendDate().isBefore(thirtyDaysAgo))
                    .collect(Collectors.toList());
            logger.info("Found {} active friend requests between '{}' and '{}'",
                    results.size(), user1.getName(), user2.getName());
            return results;
        } catch (Exception e) {
            logger.error("Error finding active friend requests: {}", e.getMessage(), e);
            return List.of();
        }
    }

    public long getTotalRequests() {
        long total = getAll().size();
        logger.info("Total friend requests: {}", total);
        return total;
    }
}