package ua.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.model.User;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class UserRepository extends GenericReppository<User> {
    private static final Logger logger = LoggerFactory.getLogger(UserRepository.class);

    public UserRepository() {
        super(User::username, "User");
    }

    public List<User> findByUsername(String usernamePart) {
        if (usernamePart == null || usernamePart.trim().isEmpty()) {
            logger.warn("Attempted to search with null or empty username");
            return List.of();
        }

        String searchTerm = usernamePart.trim().toLowerCase();
        List<User> results = getAll().stream()
                .filter(user -> user.username().toLowerCase().contains(searchTerm))
                .collect(Collectors.toList());

        logger.info("Found {} users with username containing '{}'", results.size(), usernamePart);
        return results;
    }

    public List<User> findByEmailDomain(String domain) {
        if (domain == null || domain.trim().isEmpty()) {
            logger.warn("Attempted to search with null or empty email domain");
            return List.of();
        }

        String searchDomain = domain.trim().toLowerCase();
        List<User> results = getAll().stream()
                .filter(user -> user.email().toLowerCase().endsWith(searchDomain))
                .collect(Collectors.toList());

        logger.info("Found {} users with email domain '{}'", results.size(), domain);
        return results;
    }

    public List<User> findByRegistrationDateRange(java.time.LocalDate from, java.time.LocalDate to) {
        if (from == null || to == null || from.isAfter(to)) {
            logger.warn("Invalid registration date range: {} - {}", from, to);
            return List.of();
        }

        List<User> results = getAll().stream()
                .filter(user -> !user.registrationDate().isBefore(from) && !user.registrationDate().isAfter(to))
                .collect(Collectors.toList());

        logger.info("Found {} users registered between {} and {}", results.size(), from, to);
        return results;
    }

    public List<User> sortByUsername() {
        List<User> allUsers = getAll();
        allUsers.sort(Comparator.comparing(User::username));
        logger.info("Sorted {} by username in ascending order", "User");
        return allUsers;
    }

    public List<User> sortByEmail() {
        List<User> allUsers = getAll();
        allUsers.sort(Comparator.comparing(User::email));
        logger.info("Sorted {} by email in ascending order", "User");
        return allUsers;
    }

    public List<User> sortByRegistrationDate() {
        List<User> allUsers = getAll();
        allUsers.sort(Comparator.comparing(User::registrationDate));
        logger.info("Sorted {} by registration date (oldest first)", "User");
        return allUsers;
    }

    public List<User> sortByRegistrationDateDesc() {
        List<User> allUsers = getAll();
        allUsers.sort(
                Comparator.comparing(User::registrationDate)
                        .reversed()
                        .thenComparing(User::username)
        );
        logger.info("Sorted {} by registration date (newest first) and username", "User");
        return allUsers;
    }

    public Map<String, List<User>> groupByEmailDomain() {
        Map<String, List<User>> grouped = getAll().stream()
                .collect(Collectors.groupingBy(user -> {
                    String email = user.email();
                    int atIndex = email.indexOf("@");
                    return atIndex != -1 ? email.substring(atIndex + 1).toLowerCase() : "";
                }));

        logger.info("Grouped users by email domain: {} domains", grouped.size());
        return grouped;
    }

    public Map<String, Long> countByEmailDomain() {
        Map<String, Long> counts = getAll().stream()
                .collect(Collectors.groupingBy(
                        user -> user.email().split("@")[1],
                        Collectors.counting()
                ));
        logger.info("User counts by email domain: {}", counts);
        return counts;
    }


    public long getTotalUsers() {
        long total = getAll().stream()
                .map(u -> 1L)
                .reduce(0L, Long::sum);

        logger.info("Total users: {}", total);
        return total;
    }
}
