package ua.exceptions;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom exception for data validation errors
 * Contains details about all validation failures
 */
public class InvalidDataException extends Exception {
    private final List<String> validationErrors;

    public InvalidDataException(String message) {
        super(message);
        this.validationErrors = new ArrayList<>();
        this.validationErrors.add(message);
    }

    public InvalidDataException(List<String> errors) {
        super(String.join("; ", errors));
        this.validationErrors = new ArrayList<>(errors);
    }

    public InvalidDataException(String message, Throwable cause) {
        super(message, cause);
        this.validationErrors = new ArrayList<>();
        this.validationErrors.add(message);
    }

    public List<String> getValidationErrors() {
        return new ArrayList<>(validationErrors);
    }

    public void addError(String error) {
        this.validationErrors.add(error);
    }

    @Override
    public String getMessage() {
        return String.join("; ", validationErrors);
    }
}