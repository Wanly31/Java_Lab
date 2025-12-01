package ua. util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml. jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet. http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java. util.HashMap;
import java. util.Map;

/**
 * Utility class for JSON serialization/deserialization
 */
public class JsonUtil {
    private static final Logger logger = LoggerFactory.getLogger(JsonUtil.class);
    private static final ObjectMapper objectMapper;

    static {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        objectMapper.enable(SerializationFeature. INDENT_OUTPUT);
    }

    public static ObjectMapper getObjectMapper() {
        return objectMapper;
    }

    /**
     * Serialize object to JSON string
     */
    public static String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            logger. error("Error serializing object to JSON: {}", e.getMessage(), e);
            return "{}";
        }
    }

    /**
     * Deserialize JSON string to object
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (Exception e) {
            logger.error("Error deserializing JSON to object: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Read JSON from request body
     */
    public static <T> T readFromRequest(HttpServletRequest request, Class<T> clazz) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader. readLine()) != null) {
                sb.append(line);
            }
        }
        String json = sb.toString();
        logger.debug("Request body: {}", json);
        return fromJson(json, clazz);
    }

    /**
     * Write JSON response
     */
    public static void writeJsonResponse(HttpServletResponse response, int status, Object data) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(status);

        String json = toJson(data);
        try (PrintWriter writer = response.getWriter()) {
            writer.write(json);
            writer.flush();
        }
        logger.debug("Response [{}]: {}", status, json);
    }

    /**
     * Write error response
     */
    public static void writeErrorResponse(HttpServletResponse response, int status, String message) throws IOException {
        Map<String, Object> error = new HashMap<>();
        error. put("status", status);
        error.put("error", message);
        error.put("timestamp", System.currentTimeMillis());
        writeJsonResponse(response, status, error);
    }

    /**
     * Write success response with message
     */
    public static void writeSuccessResponse(HttpServletResponse response, String message, Object data) throws IOException {
        Map<String, Object> result = new HashMap<>();
        result.put("status", 200);
        result.put("message", message);
        result. put("data", data);
        result.put("timestamp", System.currentTimeMillis());
        writeJsonResponse(response, 200, result);
    }
}