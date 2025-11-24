package ua.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.model.Comment;
import ua.model.User;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Thread-safe repository for managing Comment objects
 */
public class CommentRepository extends GenericReppository<Comment> {
    private static final Logger logger = LoggerFactory.getLogger(CommentRepository.class);

    public CommentRepository() {
        super(comment -> comment.getPostId() + "|" + comment.getUser().getName(), "Comment");
    }

    public List<Comment> findByPostId(String postId) {
        if (postId == null || postId.isBlank()) {
            logger.warn("Attempted to find comments with blank postId");
            return List.of();
        }

        try {
            List<Comment> results = getAll().parallelStream()
                    .filter(c -> c.getPostId().equals(postId))
                    .collect(Collectors.toList());
            logger.info("Found {} comments for post '{}'", results.size(), postId);
            return results;
        } catch (Exception e) {
            logger.error("Error finding comments by postId: {}", e.getMessage(), e);
            return List.of();
        }
    }

    public List<Comment> findByUser(User user) {
        if (user == null) {
            logger.warn("Attempted to find comments with null user");
            return List.of();
        }

        try {
            List<Comment> results = getAll().parallelStream()
                    .filter(c -> c.getUser().equals(user))
                    .collect(Collectors.toList());
            logger.info("Found {} comments by user '{}'", results.size(), user.getName());
            return results;
        } catch (Exception e) {
            logger.error("Error finding comments by user: {}", e.getMessage(), e);
            return List.of();
        }
    }

    public Map<String, List<Comment>> groupByPostId() {
        try {
            Map<String, List<Comment>> grouped = getAll().parallelStream()
                    .collect(Collectors.groupingByConcurrent(
                            Comment::getPostId,
                            ConcurrentHashMap::new,
                            Collectors.toList()
                    ));
            logger.info("Grouped comments by post: {} posts", grouped.size());
            return grouped;
        } catch (Exception e) {
            logger.error("Error grouping comments: {}", e.getMessage(), e);
            return new ConcurrentHashMap<>();
        }
    }

    public List<Comment> findRecentComments(int daysAgo) {
        try {
            LocalDate threshold = LocalDate.now().minusDays(daysAgo);
            List<Comment> results = getAll().parallelStream()
                    .filter(c -> !c.getCommentDate().isBefore(threshold))
                    .collect(Collectors.toList());
            logger.info("Found {} recent comments (last {} days)", results.size(), daysAgo);
            return results;
        } catch (Exception e) {
            logger.error("Error finding recent comments: {}", e.getMessage(), e);
            return List.of();
        }
    }

    public long countByPostId(String postId) {
        if (postId == null || postId.isBlank()) return 0;

        try {
            long count = getAll().parallelStream()
                    .filter(c -> c.getPostId().equals(postId))
                    .count();
            logger.debug("Post '{}' has {} comments", postId, count);
            return count;
        } catch (Exception e) {
            logger.error("Error counting comments: {}", e.getMessage(), e);
            return 0;
        }
    }
}