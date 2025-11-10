package ua.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.model.Post;
import ua.model.User;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PostRepository extends GenericReppository<Post> {
    private static final Logger logger = LoggerFactory.getLogger(PostRepository.class);

    public PostRepository() {
        super(post -> post.getUser().getName() + "|" + post.getDate(), "Post");
    }

    // --- Sorting ---

    public List<Post> sortByDateAsc() {
        List<Post> allPosts = getAll();
        allPosts.sort((p1, p2) -> p1.getDate().compareTo(p2.getDate()));
        logger.info("Sorted Post by postDate ascending");
        return allPosts;
    }

    public List<Post> sortByDateDesc() {
        List<Post> allPosts = getAll();
        allPosts.sort((p1, p2) -> p2.getDate().compareTo(p1.getDate()));
        logger.info("Sorted Post by postDate descending");
        return allPosts;
    }

    public List<Post> sortByUserThenDate() {
        List<Post> allPosts = getAll();
        allPosts.sort(
                Comparator.comparing((Post p) -> p.getUser().getName())
                        .thenComparing(Post::getDate)
        );
        logger.info("Sorted Post by user then postDate");
        return allPosts;
    }

    // --- Filtering / Searching ---

    public List<Post> findByUser(User user) {
        if (user == null) return List.of();
        List<Post> results = getAll().stream()
                .filter(p -> p.getUser().equals(user))
                .collect(Collectors.toList());
        logger.info("Found {} posts for user {}", results.size(), user.getName());
        return results;
    }

    public List<Post> findByDateRange(LocalDate from, LocalDate to) {
        if (from == null || to == null || from.isAfter(to)) return List.of();
        List<Post> results = getAll().stream()
                .filter(p -> !p.getDate().isBefore(from) && !p.getDate().isAfter(to))
                .collect(Collectors.toList());
        logger.info("Found {} posts from {} to {}", results.size(), from, to);
        return results;
    }

    public List<Post> findByContentKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) return List.of();
        String lower = keyword.toLowerCase();
        List<Post> results = getAll().stream()
                .filter(p -> p.getContent() != null && p.getContent().toLowerCase().contains(lower))
                .collect(Collectors.toList());
        logger.info("Found {} posts containing '{}'", results.size(), keyword);
        return results;
    }

    // --- Grouping ---

    public Map<User, List<Post>> groupByUser() {
        Map<User, List<Post>> grouped = getAll().stream()
                .collect(Collectors.groupingBy(Post::getAuthor));
        logger.info("Grouped posts by user: {} users", grouped.size());
        return grouped;
    }

    public Map<LocalDate, List<Post>> groupByDate() {
        Map<LocalDate, List<Post>> grouped = getAll().stream()
                .collect(Collectors.groupingBy(Post::getDate));
        logger.info("Grouped posts by date: {} days", grouped.size());
        return grouped;
    }

    // --- Counting ---

    public Map<User, Long> countByUser() {
        Map<User, Long> counts = getAll().stream()
                .collect(Collectors.groupingBy(Post::getAuthor, Collectors.counting()));
        logger.info("Post counts by user: {}", counts);
        return counts;
    }

    public long getTotalPosts() {
        long total = getAll().size();
        logger.info("Total posts: {}", total);
        return total;
    }
}