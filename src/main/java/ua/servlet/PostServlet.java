package ua.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta. servlet.http.HttpServletResponse;
import ua.model.Post;
import ua.model.User;
import ua.util.JsonUtil;
import ua. exceptions.InvalidDataException;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@WebServlet(urlPatterns = "/api/posts/*", loadOnStartup = 2)
public class PostServlet extends BaseServlet {

    @Override
    public String getServletInfo() {
        return "PostServlet";
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        logger.info("GET /api/posts");

        try {
            String authorName = request.getParameter("author");

            if (authorName != null && ! authorName.isEmpty()) {
                Optional<User> author = repositoryService.getUserByName(authorName);
                if (author.isPresent()) {
                    List<Post> posts = repositoryService.getPostsByUser(author.get());
                    logger.info("Returning {} posts by {}", posts.size(), authorName);
                    sendJson(response, posts);
                } else {
                    sendError(response, HttpServletResponse.SC_NOT_FOUND,
                            "Author not found: " + authorName);
                }
            } else {
                List<Post> posts = repositoryService.getAllPosts();
                logger.info("Returning {} posts", posts.size());
                sendJson(response, posts);
            }
        } catch (Exception e) {
            logger.error("Error in GET /api/posts: {}", e.getMessage(), e);
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        logger. info("POST /api/posts");

        try {
            PostDTO dto = JsonUtil.readFromRequest(request, PostDTO.class);

            if (dto == null) {
                sendError(response, HttpServletResponse. SC_BAD_REQUEST, "Invalid JSON body");
                return;
            }

            Optional<User> author = repositoryService.getUserByName(dto.authorName);
            if (author. isEmpty()) {
                sendError(response, HttpServletResponse.SC_NOT_FOUND,
                        "Author not found: " + dto.authorName);
                return;
            }

            Post post = new Post(
                    author.get(),
                    dto. content,
                    dto.date != null ? dto.date : LocalDate.now()
            );

            Post created = repositoryService.createPost(post);
            logger.info("Created post by: {}", dto.authorName);

            response.setStatus(HttpServletResponse.SC_CREATED);
            sendSuccess(response, "Post created successfully", created);

        } catch (InvalidDataException e) {
            logger.error("Validation error: {}", e.getMessage());
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, e. getMessage());
        } catch (Exception e) {
            logger.error("Error in POST /api/posts: {}", e.getMessage(), e);
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e. getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        logger. info("DELETE /api/posts");

        try {
            String indexStr = extractIdFromPath(request);

            if (indexStr == null || indexStr.isEmpty()) {
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Post index required");
                return;
            }

            int index = Integer.parseInt(indexStr);
            List<Post> posts = repositoryService.getAllPosts();

            if (index < 0 || index >= posts.size()) {
                sendError(response, HttpServletResponse.SC_NOT_FOUND, "Post not found at index: " + index);
                return;
            }

            Post postToDelete = posts.get(index);
            boolean deleted = repositoryService.deletePost(postToDelete);

            if (deleted) {
                logger.info("Deleted post at index: {}", index);
                sendSuccess(response, "Post deleted successfully", null);
            } else {
                sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to delete post");
            }

        } catch (NumberFormatException e) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid post index");
        } catch (Exception e) {
            logger.error("Error in DELETE /api/posts: {}", e.getMessage(), e);
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    public static class PostDTO {
        public String authorName;
        public String content;
        public LocalDate date;
    }
}