package ua.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet. http.HttpServletResponse;
import ua.model.User;
import ua.util.JsonUtil;
import ua.exceptions.InvalidDataException;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@WebServlet(urlPatterns = "/api/users/*", loadOnStartup = 1)
public class UserServlet extends BaseServlet {

    @Override
    public String getServletInfo() {
        return "UserServlet";
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        logger.info("GET /api/users");

        try {
            String id = extractIdFromPath(request);

            if (id == null || id.isEmpty()) {
                List<User> users = repositoryService.getAllUsers();
                logger. info("Returning {} users", users.size());
                sendJson(response, users);
            } else {
                Optional<User> user = repositoryService.getUserByName(id);
                if (user.isPresent()) {
                    logger.info("Found user: {}", id);
                    sendJson(response, user. get());
                } else {
                    logger.warn("User not found: {}", id);
                    sendError(response, HttpServletResponse. SC_NOT_FOUND, "User not found: " + id);
                }
            }
        } catch (Exception e) {
            logger.error("Error in GET /api/users: {}", e.getMessage(), e);
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        logger.info("POST /api/users");

        try {
            UserDTO dto = JsonUtil.readFromRequest(request, UserDTO.class);

            if (dto == null) {
                sendError(response, HttpServletResponse. SC_BAD_REQUEST, "Invalid JSON body");
                return;
            }

            User user = new User(
                    dto. name,
                    dto.email,
                    dto.registrationDate != null ? dto.registrationDate : LocalDate.now()
            );

            if (repositoryService.getUserByName(user.getName()).isPresent()) {
                sendError(response, HttpServletResponse. SC_CONFLICT,
                        "User already exists: " + user.getName());
                return;
            }

            User created = repositoryService.createUser(user);
            logger.info("Created user: {}", created. getName());

            response.setStatus(HttpServletResponse.SC_CREATED);
            sendSuccess(response, "User created successfully", created);

        } catch (InvalidDataException e) {
            logger.error("Validation error: {}", e. getMessage());
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            logger.error("Error in POST /api/users: {}", e.getMessage(), e);
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        logger.info("PUT /api/users");

        try {
            String name = extractIdFromPath(request);

            if (name == null || name.isEmpty()) {
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "User name required in path");
                return;
            }

            UserDTO dto = JsonUtil.readFromRequest(request, UserDTO.class);

            if (dto == null) {
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid JSON body");
                return;
            }

            User updatedUser = new User(
                    dto.name != null ? dto.name : name,
                    dto.email,
                    dto.registrationDate != null ? dto.registrationDate : LocalDate.now()
            );

            Optional<User> result = repositoryService.updateUser(name, updatedUser);

            if (result. isPresent()) {
                logger.info("Updated user: {}", name);
                sendSuccess(response, "User updated successfully", result. get());
            } else {
                sendError(response, HttpServletResponse.SC_NOT_FOUND, "User not found: " + name);
            }

        } catch (InvalidDataException e) {
            logger.error("Validation error: {}", e.getMessage());
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            logger.error("Error in PUT /api/users: {}", e.getMessage(), e);
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        logger.info("DELETE /api/users");

        try {
            String name = extractIdFromPath(request);

            if (name == null || name.isEmpty()) {
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "User name required in path");
                return;
            }

            boolean deleted = repositoryService.deleteUser(name);

            if (deleted) {
                logger. info("Deleted user: {}", name);
                sendSuccess(response, "User deleted successfully", null);
            } else {
                sendError(response, HttpServletResponse.SC_NOT_FOUND, "User not found: " + name);
            }

        } catch (Exception e) {
            logger.error("Error in DELETE /api/users: {}", e.getMessage(), e);
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    public static class UserDTO {
        public String name;
        public String email;
        public LocalDate registrationDate;
    }
}