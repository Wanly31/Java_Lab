package ua.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.model.Post;

import java.util.Comparator;
import java.util.List;

public class PostRepository extends GenericReppository<Post> {
    private static final Logger logger = LoggerFactory.getLogger(PostRepository.class);

    public PostRepository() {
        super(post -> post.getUser().username() + "|" + post.getPostDate(), "Post");
    }

    public List<Post> sortByDateAsc() {
        List<Post> allPosts = getAll();
        allPosts.sort(Comparator.comparing(Post::getPostDate));
        logger.info("Sorted Post by postDate ascending");
        return allPosts;
    }

    public List<Post> sortByDateDesc() {
        List<Post> allPosts = getAll();
        allPosts.sort(Comparator.comparing(Post::getPostDate).reversed());
        logger.info("Sorted Post by postDate descending");
        return allPosts;
    }

    public List<Post> sortByUserThenDate() {
        List<Post> allPosts = getAll();
        allPosts.sort(
                Comparator.comparing((Post p) -> p.getUser().username())
                        .thenComparing(Post::getPostDate)
        );
        logger.info("Sorted Post by user then postDate");
        return allPosts;
    }
}
