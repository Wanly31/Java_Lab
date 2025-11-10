package ua.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.model.User;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class UserRepository extends GenericReppository<User> {
    private static final Logger logger = LoggerFactory.getLogger(UserRepository.class);

    public UserRepository() {
        super(User::getName, "User");
    }

    // --- Filtering / Searching ---

    public List<User> findByNameContaining(String searchTerm) {
        if (searchTerm == null || searchTerm.isBlank()) return List.of();
        String lower = searchTerm.toLowerCase();
        List<User> results = getAll().stream()
                .filter(user -> user.getName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
        logger.info("Found {} users with name containing '{}'", results.size(), searchTerm);
        return results;
    }

    public List<User> findByDomain(String searchDomain) {
        if (searchDomain == null || searchDomain.isBlank()) return List.of();
        String lower = searchDomain.toLowerCase();
        List<User> results = getAll().stream()
                .filter(user -> user.getEmail().toLowerCase().endsWith(lower))
                .collect(Collectors.toList());
        logger.info("Found {} users with domain '{}'", results.size(), searchDomain);
        return results;
    }

    public List<User> findByRegistrationDateRange(LocalDate from, LocalDate to) {
        if (from == null || to == null || from.isAfter(to)) return List.of();
        List<User> results = getAll().stream()
                .filter(user -> !user.getRegistrationDate().isBefore(from) && !user.getRegistrationDate().isAfter(to))
                .collect(Collectors.toList());
        logger.info("Found {} users registered between {} and {}", results.size(), from, to);
        return results;
    }

    // --- Sorting ---

    public List<User> sortByName() {
        List<User> allUsers = getAll();
        allUsers.sort(Comparator.comparing(User::getName));
        logger.info("Sorted users by name");
        return allUsers;
    }

    public List<User> sortByEmail() {
        List<User> allUsers = getAll();
        allUsers.sort(Comparator.comparing(User::getEmail));
        logger.info("Sorted users by email");
        return allUsers;
    }

    public List<User> sortByRegistrationDate() {
        List<User> allUsers = getAll();
        allUsers.sort(Comparator.comparing(User::getRegistrationDate));
        logger.info("Sorted users by registration date");
        return allUsers;
    }

    public List<User> sortByRegistrationDateThenName() {
        List<User> allUsers = getAll();
        allUsers.sort(
                Comparator.comparing(User::getRegistrationDate)
                        .thenComparing(User::getName)
        );
        logger.info("Sorted users by registration date then name");
        return allUsers;
    }

    // --- Statistics ---

    public Map<String, Long> getUserCountByDomain() {
        Map<String, Long> domainCounts = getAll().stream()
                .collect(Collectors.groupingBy(
                        user -> {
                            String email = user.getEmail();
                            return email.substring(email.indexOf('@') + 1);
                        },
                        Collectors.counting()
                ));
        logger.info("User counts by domain: {}", domainCounts);
        return domainCounts;
    }

    public Map<String, List<User>> groupByEmailDomain() {
        Map<String, List<User>> grouped = getAll().stream()
                .collect(Collectors.groupingBy(
                        user -> user.getEmail().split("@")[1],
                        Collectors.toList()
                ));
        logger.info("Grouped users by email domain: {} domains", grouped.size());
        return grouped;
    }

    public long getTotalUsers() {
        long total = getAll().size();
        logger.info("Total users: {}", total);
        return total;
    }
}