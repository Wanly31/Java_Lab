package ua.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.exceptions.InvalidDataException;

import java.util.*;

/**
 * Generic repository for managing collections of objects with validation support
 */
public class GenericReppository<T> {
    private static final Logger logger = LoggerFactory.getLogger(GenericReppository.class);

    private final List<T> items;
    private final IdentityExtractor<T> identityExtractor;
    private final String entityType;

    public GenericReppository(IdentityExtractor<T> identityExtractor, String entityType) {
        this.items = new ArrayList<>();
        this.identityExtractor = identityExtractor;
        this.entityType = entityType;
        logger.info("Created repository for {}", entityType);
    }

    /**
     * Add an item to the repository with validation
     */
    public boolean add(T item) {
        logger.debug("Attempting to add {} to repository", entityType);

        if (item == null) {
            logger.warn("Attempted to add null {} to repository", entityType);
            return false;
        }

        try {
            // Validate the item before adding (if it's a model object, validation should already be done)
            boolean added = items.add(item);
            if (added) {
                logger.info("Successfully added {} to repository: {}", entityType, identityExtractor.extractIdentity(item));
            }
            return added;
        } catch (Exception e) {
            logger.error("Failed to add {} to repository: {}", entityType, e.getMessage(), e);
            return false;
        }
    }

    /**
     * Add an item with explicit validation logging
     */
    public boolean addWithValidation(T item) throws InvalidDataException {
        logger.debug("Attempting to add {} to repository with validation", entityType);

        if (item == null) {
            String error = entityType + " cannot be null";
            logger.error("Validation failed: {}", error);
            throw new InvalidDataException(error);
        }

        try {
            boolean added = items.add(item);
            if (added) {
                logger.info("Successfully added validated {} to repository: {}", entityType, identityExtractor.extractIdentity(item));
            }
            return added;
        } catch (Exception e) {
            logger.error("Failed to add validated {} to repository: {}", entityType, e.getMessage(), e);
            throw new InvalidDataException("Failed to add " + entityType + " to repository: " + e.getMessage(), e);
        }
    }

    /**
     * Remove an item using equals() method - RECOMMENDED APPROACH
     */
    public boolean remove(T item) {
        if (item == null) {
            logger.warn("Attempted to remove null {} from repository", entityType);
            return false;
        }

        try {
            boolean removed = items.remove(item); // Uses equals() internally
            if (removed) {
                logger.info("Successfully removed {} from repository: {}", entityType, identityExtractor.extractIdentity(item));
            } else {
                logger.warn("Failed to remove {} from repository (not found): {}", entityType, identityExtractor.extractIdentity(item));
            }
            return removed;
        } catch (Exception e) {
            logger.error("Error removing {} from repository: {}", entityType, e.getMessage(), e);
            return false;
        }
    }

    /**
     * Remove by identity - alternative approach when you only have the identity
     */
    public boolean removeByIdentity(String identity) {
        if (identity == null) {
            logger.warn("Attempted to remove {} with null identity from repository", entityType);
            return false;
        }

        try {
            Optional<T> itemToRemove = items.stream()
                    .filter(item -> identity.equals(identityExtractor.extractIdentity(item)))
                    .findFirst();

            if (itemToRemove.isPresent()) {
                boolean removed = items.remove(itemToRemove.get());
                if (removed) {
                    logger.info("Successfully removed {} by identity from repository: {}", entityType, identity);
                }
                return removed;
            } else {
                logger.warn("No {} found with identity: {} to remove from repository", entityType, identity);
                return false;
            }
        } catch (Exception e) {
            logger.error("Error removing {} by identity from repository: {}", entityType, e.getMessage(), e);
            return false;
        }
    }

    /**
     * Check if repository contains an item using equals()
     */
    public boolean contains(T item) {
        return items.contains(item); // Uses equals() internally
    }

    /**
     * Check if repository contains an item with given identity
     */
    public boolean containsIdentity(String identity) {
        return findByIdentity(identity).isPresent();
    }

    public Optional<T> findByIdentity(String identity) {
        if (identity == null) {
            logger.warn("Attempted to find {} with null identity in repository", entityType);
            return Optional.empty();
        }

        try {
            Optional<T> result = items.stream()
                    .filter(item -> identity.equals(identityExtractor.extractIdentity(item)))
                    .findFirst();

            if (result.isPresent()) {
                logger.debug("Found {} with identity in repository: {}", entityType, identity);
            } else {
                logger.debug("No {} found with identity in repository: {}", entityType, identity);
            }

            return result;
        } catch (Exception e) {
            logger.error("Error finding {} by identity in repository: {}", entityType, e.getMessage(), e);
            return Optional.empty();
        }
    }

    public List<T> getAll() {
        logger.debug("Retrieved all {} items from repository. Count: {}", entityType, items.size());
        return new ArrayList<>(items);
    }

    public int size() {
        return items.size();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public void clear() {
        int sizeBefore = items.size();
        items.clear();
        logger.info("Cleared repository. Removed {} {} items", sizeBefore, entityType);
    }

    // Add sort by identity
    public void sortByIdentity(boolean asc) {
        try {
            items.sort(Comparator.comparing(identityExtractor::extractIdentity));
            if (!asc) {
                Collections.reverse(items);
            }
            logger.info("Successfully sorted {} by identity in {} order", entityType, asc ? "ascending" : "descending");
        } catch (Exception e) {
            logger.error("Error sorting {} by identity: {}", entityType, e.getMessage(), e);
        }
    }

    public void sortByIdentity(String order) {
        boolean asc = !"desc".equalsIgnoreCase(order);
        logger.debug("sortByIdentity called with order: '{}', interpreted as: {}", order, asc ? "ascending" : "descending");
        sortByIdentity(asc);
    }

    List<T> getItemsForTesting() {
        return items;
    }
}