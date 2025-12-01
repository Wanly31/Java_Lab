package ua.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet. http.HttpServletResponse;
import ua.model.Comment;
import ua.model.User;
import ua.util.JsonUtil;
import ua.exceptions. InvalidDataException;

import java. io.IOException;
import java. time.LocalDate;
import java.util.List;
import java.util.Optional;

@WebServlet(urlPatterns = "/api/comments/*", loadOnStartup = 3)
public class CommentServlet extends BaseServlet {

    @Override
    public String getServletInfo() {
        return "CommentServlet";
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        logger.info("GET /api/comments");

        try {
            String postId = request.getParameter("postId");

            if (postId != null && !postId.isEmpty()) {
                List<Comment> comments = repositoryService.getCommentsByPostId(postId);
                logger.info("Returning {} comments for post {}", comments.size(), postId);
                sendJson(response, comments);
            } else {
                List<Comment> comments = repositoryService.getAllComments();
                logger.info("Returning {} comments", comments.size());
                sendJson(response, comments);
            }
        } catch (Exception e) {
            logger.error("Error in GET /api/comments: {}", e.getMessage(), e);
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        logger. info("POST /api/comments");

        try {
            CommentDTO dto = JsonUtil.readFromRequest(request, CommentDTO. class);

            if (dto == null) {
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid JSON body");
                return;
            }

            Optional<User> user = repositoryService.getUserByName(dto.userName);
            if (user.isEmpty()) {
                sendError(response, HttpServletResponse.SC_NOT_FOUND,
                        "User not found: " + dto.userName);
                return;
            }

            Comment comment = new Comment(
                    dto.postId,
                    user.get(),
                    dto. content,
                    dto.commentDate != null ? dto.commentDate : LocalDate.now()
            );

            Comment created = repositoryService.createComment(comment);
            logger.info("Created comment for post: {} by: {}", dto.postId, dto.userName);

            response.setStatus(HttpServletResponse.SC_CREATED);
            sendSuccess(response, "Comment created successfully", created);

        } catch (InvalidDataException e) {
            logger. error("Validation error: {}", e.getMessage());
            sendError(response, HttpServletResponse. SC_BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            logger. error("Error in POST /api/comments: {}", e.getMessage(), e);
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        logger. info("DELETE /api/comments");

        try {
            String indexStr = extractIdFromPath(request);

            if (indexStr == null || indexStr.isEmpty()) {
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Comment index required");
                return;
            }

            int index = Integer. parseInt(indexStr);
            List<Comment> comments = repositoryService.getAllComments();

            if (index < 0 || index >= comments.size()) {
                sendError(response, HttpServletResponse.SC_NOT_FOUND, "Comment not found at index: " + index);
                return;
            }

            Comment commentToDelete = comments.get(index);
            boolean deleted = repositoryService.deleteComment(commentToDelete);

            if (deleted) {
                logger.info("Deleted comment at index: {}", index);
                sendSuccess(response, "Comment deleted successfully", null);
            } else {
                sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to delete comment");
            }

        } catch (NumberFormatException e) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid comment index");
        } catch (Exception e) {
            logger.error("Error in DELETE /api/comments: {}", e.getMessage(), e);
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    public static class CommentDTO {
        public String postId;
        public String userName;
        public String content;
        public LocalDate commentDate;
    }
}