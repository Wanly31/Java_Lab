package ua.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet. http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j. Logger;
import org.slf4j.LoggerFactory;
import ua.service.RepositoryService;
import ua.util.JsonUtil;
import java.io.IOException;

public abstract class BaseServlet extends HttpServlet {
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    protected RepositoryService repositoryService;
    private int requestCount = 0;

    @Override
    public void init() throws ServletException {
        super. init();
        logger.info("╔════════════════════════════════════════════════════════════════╗");
        logger.info("║ SERVLET LIFECYCLE: init() - {} ", getServletInfo());
        logger.info("╚════════════════════════════════════════════════════════════════╝");

        repositoryService = RepositoryService. getInstance();
        logger.info("✓ {} initialized successfully", getServletInfo());
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        requestCount++;
        logger.debug("SERVLET LIFECYCLE: service() - Request #{} to {}",
                requestCount, getServletInfo());

        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp. setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type");

        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            resp. setStatus(HttpServletResponse. SC_OK);
            return;
        }

        super.service(req, resp);
    }

    @Override
    public void destroy() {
        logger. info("╔════════════════════════════════════════════════════════════════╗");
        logger.info("║ SERVLET LIFECYCLE: destroy() - {} ", getServletInfo());
        logger.info("║ Total requests handled: {} ", requestCount);
        logger.info("╚════════════════════════════════════════════════════════════════╝");
        super.destroy();
    }

    @Override
    public abstract String getServletInfo();

    protected String extractIdFromPath(HttpServletRequest request) {
        String pathInfo = request.getPathInfo();
        if (pathInfo != null && pathInfo.length() > 1) {
            return pathInfo.substring(1);
        }
        return null;
    }

    protected void sendError(HttpServletResponse response, int status, String message)
            throws IOException {
        logger.error("Error {}: {}", status, message);
        JsonUtil.writeErrorResponse(response, status, message);
    }

    protected void sendSuccess(HttpServletResponse response, String message, Object data)
            throws IOException {
        JsonUtil.writeSuccessResponse(response, message, data);
    }

    protected void sendJson(HttpServletResponse response, Object data) throws IOException {
        JsonUtil.writeJsonResponse(response, HttpServletResponse.SC_OK, data);
    }
}