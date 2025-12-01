package ua.client;

import org. slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.util.JsonUtil;

import java. net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java. time.Duration;

public class ApiClient {
    private static final Logger logger = LoggerFactory.getLogger(ApiClient.class);
    private static final String BASE_URL = "http://localhost:8080/api";

    private final HttpClient client;

    public ApiClient() {
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * GET request
     */
    public String get(String endpoint) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI. create(BASE_URL + endpoint))
                .GET()
                . header("Accept", "application/json")
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers. ofString());
        logger.info("GET {} -> Status: {}", endpoint, response.statusCode());
        return response.body();
    }

    /**
     * POST request
     */
    public String post(String endpoint, Object body) throws Exception {
        String json = JsonUtil.toJson(body);

        HttpRequest request = HttpRequest. newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .POST(HttpRequest.BodyPublishers. ofString(json))
                . header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers. ofString());
        logger.info("POST {} -> Status: {}", endpoint, response.statusCode());
        return response.body();
    }

    /**
     * PUT request
     */
    public String put(String endpoint, Object body) throws Exception {
        String json = JsonUtil.toJson(body);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                . PUT(HttpRequest.BodyPublishers.ofString(json))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        logger.info("PUT {} -> Status: {}", endpoint, response.statusCode());
        return response.body();
    }

    /**
     * DELETE request
     */
    public String delete(String endpoint) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .DELETE()
                .header("Accept", "application/json")
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        logger.info("DELETE {} -> Status: {}", endpoint, response.statusCode());
        return response.body();
    }

    /**
     * Demo client
     */
    public static void main(String[] args) {
        ApiClient client = new ApiClient();

        logger.info("╔════════════════════════════════════════════════════════════════╗");
        logger.info("║             REST API CLIENT DEMONSTRATION                       ║");
        logger.info("╚════════════════════════════════════════════════════════════════╝");

        try {
            // ===== GET ALL USERS =====
            logger.info("\n--- GET ALL USERS ---");
            String users = client.get("/users");
            System.out.println("Users: " + users);

            // ===== CREATE USER =====
            logger.info("\n--- CREATE USER ---");
            var newUser = new java.util.HashMap<String, Object>();
            newUser.put("name", "TestUser");
            newUser.put("email", "test@example. com");
            newUser.put("registrationDate", "2024-01-15");
            String createdUser = client.post("/users", newUser);
            System.out.println("Created: " + createdUser);

            // ===== GET USER BY NAME =====
            logger.info("\n--- GET USER BY NAME ---");
            String user = client.get("/users/TestUser");
            System.out. println("User: " + user);

            // ===== UPDATE USER =====
            logger.info("\n--- UPDATE USER ---");
            newUser.put("email", "updated@example.com");
            String updatedUser = client.put("/users/TestUser", newUser);
            System.out.println("Updated: " + updatedUser);

            // ===== GET ALL POSTS =====
            logger. info("\n--- GET ALL POSTS ---");
            String posts = client.get("/posts");
            System.out.println("Posts: " + posts);

            // ===== CREATE POST =====
            logger.info("\n--- CREATE POST ---");
            var newPost = new java.util.HashMap<String, Object>();
            newPost.put("authorName", "TestUser");
            newPost.put("content", "This is a test post from API client!");
            newPost.put("date", "2024-01-20");
            String createdPost = client.post("/posts", newPost);
            System.out.println("Created: " + createdPost);

            // ===== GET ALL COMMENTS =====
            logger. info("\n--- GET ALL COMMENTS ---");
            String comments = client.get("/comments");
            System.out.println("Comments: " + comments);

            // ===== DELETE USER =====
            logger.info("\n--- DELETE USER ---");
            String deleteResult = client.delete("/users/TestUser");
            System.out. println("Deleted: " + deleteResult);

            logger.info("\n✓ API Client demonstration completed!");

        } catch (Exception e) {
            logger.error("Error: {}", e.getMessage(), e);
        }
    }
}