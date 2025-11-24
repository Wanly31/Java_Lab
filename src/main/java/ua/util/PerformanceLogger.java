package ua.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for logging and comparing performance of different execution approaches
 */
public class PerformanceLogger {
    private static final Logger logger = LoggerFactory.getLogger(PerformanceLogger.class);

    private final Map<String, PerformanceMetrics> metrics = new HashMap<>();

    public static class PerformanceMetrics {
        public final String operation;
        public final String method;
        public final long startTime;
        public long endTime;
        public long duration;
        public int itemsProcessed;
        public String result;
        public Exception error;

        public PerformanceMetrics(String operation, String method) {
            this.operation = operation;
            this.method = method;
            this.startTime = System.currentTimeMillis();
            this.itemsProcessed = 0;
        }

        public void end() {
            this.endTime = System.currentTimeMillis();
            this.duration = endTime - startTime;
        }

        @Override
        public String toString() {
            return String.format(
                    "[%s] %s - Duration: %d ms, Items: %d, Result: %s%s",
                    method, operation, duration, itemsProcessed, result,
                    error != null ? ", Error: " + error.getMessage() : ""
            );
        }
    }

    public PerformanceMetrics startOperation(String operation, String method) {
        logger.info("▶ Starting {} using {}", operation, method);
        PerformanceMetrics metric = new PerformanceMetrics(operation, method);
        String key = operation + "_" + method;
        metrics.put(key, metric);
        return metric;
    }

    public void endOperation(PerformanceMetrics metric) {
        metric.end();
        logger.info("✓ Completed: {}", metric);
    }

    public void recordError(PerformanceMetrics metric, Exception error) {
        metric.error = error;
        metric.end();
        logger.error("✗ Error in {}: {}", metric.operation, error.getMessage(), error);
    }

    public void compareResults(String operation, Map<String, PerformanceMetrics> results) {
        logger.info("\n========== PERFORMANCE COMPARISON: {} ==========", operation);

        results.forEach((method, metric) -> {
            logger.info("{}", metric);
        });

        if (results.size() > 1) {
            PerformanceMetrics fastest = results.values().stream()
                    .min((m1, m2) -> Long.compare(m1.duration, m2.duration))
                    .orElse(null);

            if (fastest != null) {
                logger.info("⚡ FASTEST: {} ({} ms)", fastest.method, fastest.duration);

                results.forEach((method, metric) -> {
                    if (!method.equals(fastest.method)) {
                        double ratio = (double) metric.duration / fastest.duration;
                        logger.info("  {} is {:.2f}x slower", method, ratio);
                    }
                });
            }
        }

        logger.info("=========================================\n");
    }

    public void logThreadInfo(String operation) {
        Thread current = Thread.currentThread();
        logger.info("[THREAD] Operation: {}, Thread: {} (ID: {}), Active threads: {}",
                operation,
                current.getName(),
                current.getId(),
                Thread.activeCount());
    }

    public void logProcessing(String operation, int total, int processed) {
        logger.info("[PROCESSING] {}: {}/{} items processed ({:.1f}%)",
                operation, processed, total, (double) processed / total * 100);
    }

    public void logBatchStart(String operation, int batchSize) {
        logger.info("[BATCH] Starting {} with batch size: {}", operation, batchSize);
    }

    public void logBatchComplete(String operation, int batchCount) {
        logger.info("[BATCH] Completed {} batches for {}", batchCount, operation);
    }

    public Map<String, PerformanceMetrics> getMetrics() {
        return new HashMap<>(metrics);
    }

    public void clearMetrics() {
        metrics.clear();
        logger.debug("Cleared all performance metrics");
    }
}