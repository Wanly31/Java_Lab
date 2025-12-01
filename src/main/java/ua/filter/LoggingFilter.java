package ua.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j. Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@WebFilter(urlPatterns = "/api/*")
public class LoggingFilter implements Filter {
    private static final Logger logger = LoggerFactory.getLogger(LoggingFilter.class);
    private int requestCount = 0;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("▶ LoggingFilter initialized");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        long startTime = System.currentTimeMillis();
        requestCount++;

        String method = httpRequest.getMethod();
        String uri = httpRequest.getRequestURI();
        String queryString = httpRequest.getQueryString();

        logger.info("▶ [{}] {} {} {}",
                requestCount,
                method,
                uri,
                queryString != null ? "?" + queryString : "");

        try {
            chain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            int status = httpResponse.getStatus();

            logger.info("◀ [{}] {} {} - Status: {} - Duration: {} ms",
                    requestCount, method, uri, status, duration);
        }
    }

    @Override
    public void destroy() {
        logger.info("◀ LoggingFilter destroyed.  Total requests processed: {}", requestCount);
    }
}