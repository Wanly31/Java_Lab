package ua.service;

import ua.util.IdentityExtractor;

import java.util.*;
import java.util.logging.Logger;


public class GenericRepository<T, K> {

    // Логер для запису основних операцій
    private static final Logger LOGGER = Logger.getLogger(GenericRepository.class.getName());

    // Внутрішнє сховище. Використовуємо Map для швидкого пошуку за ключем K.
    private final Map<K, T> storage = new HashMap<>();

    // Стратегія отримання ID з об'єкта
    private final IdentityExtractor<T, K> extractor;

    /**
     * Створює новий репозиторій.
     * @param extractor Реалізація інтерфейсу, що вказує, як отримати ID з об'єкта.
     */
    public GenericRepository(IdentityExtractor<T, K> extractor) {
        if (extractor == null) {
            throw new IllegalArgumentException("IdentityExtractor cannot be null");
        }
        this.extractor = extractor;
        LOGGER.info("GenericRepository created.");
    }

    /**
     * Додає елемент до репозиторію.
     * Якщо елемент з таким ID вже існує, він не буде доданий.
     * @param item Елемент для додавання
     */
    public void add(T item) {
        if (item == null) {
            LOGGER.warning("Attempted to add a null item. Operation cancelled.");
            return;
        }

        K id = extractor.getIdentity(item);
        if (id == null) {
            LOGGER.severe("Could not extract ID for item: " + item.toString() + ". Item not added.");
            return;
        }

        // Обробка дублікатів
        if (storage.containsKey(id)) {
            LOGGER.warning("Duplicate: Item with ID = " + id + " already exists. New item not added.");
        } else {
            storage.put(id, item);
            LOGGER.info("Added item with ID = " + id);
        }
    }

    /**
     * Видаляє елемент з репозиторію за його ID.
     * @param id ID елемента для видалення
     * @return true, якщо елемент було знайдено та видалено, інакше false
     */
    public boolean remove(K id) {
        if (id == null) {
            LOGGER.warning("Attempted to remove with a null ID. Operation cancelled.");
            return false;
        }

        T removedItem = storage.remove(id);
        if (removedItem != null) {
            LOGGER.info("Removed item with ID = " + id);
            return true;
        } else {
            LOGGER.warning("Item with ID = " + id + " not found. Removal failed.");
            return false;
        }
    }

    /**
     * Повертає копію колекції всіх елементів у репозиторії.
     * @return Колекція всіх елементів
     */
    public Collection<T> getAll() {
        LOGGER.info("Retrieving all elements (" + storage.size() + " items).");
        // Повертаємо копію, щоб захистити внутрішній стан репозиторію
        return new ArrayList<>(storage.values());
    }

    /**
     * Знаходить об'єкт за його унікальним полем (identity).
     * @param id Унікальний ID для пошуку
     * @return Optional<T>, що містить об'єкт, якщо його знайдено
     */
    public Optional<T> findByIdentity(K id) {
        if (id == null) {
            LOGGER.warning("Attempted to find with a null ID.");
            return Optional.empty();
        }

        T item = storage.get(id);
        if (item != null) {
            LOGGER.info("Found item with ID = " + id);
        } else {
            LOGGER.info("Item with ID = " + id + " not found.");
        }

        return Optional.ofNullable(item);
    }

    /**
     * Допоміжний метод для тестів.
     * @return Кількість елементів у репозиторії
     */
    public int size() {
        return storage.size();
    }
}