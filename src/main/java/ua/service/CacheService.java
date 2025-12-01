package ua.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.util.JsonUtil;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file. Paths;
import java.util. ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for caching data with file persistence
 */
public class CacheService {
    private static final Logger logger = LoggerFactory.getLogger(CacheService. class);
    private static final String CACHE_DIR = "data/cache/";
    private static CacheService instance;

    private final ConcurrentHashMap<String, List<? >> cache = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = JsonUtil.getObjectMapper();

    private CacheService() {
        createCacheDirectory();
    }

    public static synchronized CacheService getInstance() {
        if (instance == null) {
            instance = new CacheService();
        }
        return instance;
    }

    private void createCacheDirectory() {
        try {
            Path path = Paths.get(CACHE_DIR);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                logger. info("Created cache directory: {}", CACHE_DIR);
            }
        } catch (IOException e) {
            logger.error("Error creating cache directory: {}", e. getMessage(), e);
        }
    }

    /**
     * Load data from file to cache
     */
    @SuppressWarnings("unchecked")
    public <T> List<T> loadFromFile(String entityName, Class<T> clazz) {
        String cacheKey = entityName.toLowerCase();

        // Check memory cache first
        if (cache. containsKey(cacheKey)) {
            logger.debug("Returning {} from memory cache", entityName);
            return (List<T>) cache.get(cacheKey);
        }

        // Load from file
        String filePath = CACHE_DIR + entityName.toLowerCase() + ".json";
        File file = new File(filePath);

        if (file.exists()) {
            try {
                CollectionType type = objectMapper.getTypeFactory()
                        .constructCollectionType(List. class, clazz);
                List<T> data = objectMapper.readValue(file, type);
                cache.put(cacheKey, data);
                logger.info("Loaded {} {} from file cache", data.size(), entityName);
                return data;
            } catch (IOException e) {
                logger. error("Error loading {} from file: {}", entityName, e.getMessage(), e);
            }
        }

        logger.info("No cache file found for {}, returning empty list", entityName);
        List<T> emptyList = new ArrayList<>();
        cache.put(cacheKey, emptyList);
        return emptyList;
    }

    /**
     * Save data to file cache
     */
    public <T> void saveToFile(String entityName, List<T> data) {
        String cacheKey = entityName. toLowerCase();
        String filePath = CACHE_DIR + entityName.toLowerCase() + ".json";

        try {
            objectMapper.writeValue(new File(filePath), data);
            cache.put(cacheKey, data);
            logger.info("Saved {} {} to file cache", data.size(), entityName);
        } catch (IOException e) {
            logger.error("Error saving {} to file: {}", entityName, e.getMessage(), e);
        }
    }

    /**
     * Update cache in memory and file
     */
    public <T> void updateCache(String entityName, List<T> data) {
        String cacheKey = entityName.toLowerCase();
        cache.put(cacheKey, data);
        saveToFile(entityName, data);
        logger.debug("Updated {} in cache", entityName);
    }

    /**
     * Get from cache
     */
    @SuppressWarnings("unchecked")
    public <T> List<T> getFromCache(String entityName) {
        String cacheKey = entityName.toLowerCase();
        return (List<T>) cache.getOrDefault(cacheKey, new ArrayList<>());
    }

    /**
     * Clear cache
     */
    public void clearCache(String entityName) {
        String cacheKey = entityName. toLowerCase();
        cache.remove(cacheKey);
        logger. info("Cleared cache for {}", entityName);
    }
}