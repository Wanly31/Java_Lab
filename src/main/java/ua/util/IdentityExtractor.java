package ua.util;

@FunctionalInterface
public interface IdentityExtractor<T, K> {
    K getIdentity(T item);
}