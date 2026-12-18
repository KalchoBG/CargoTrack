package com.cargotrack.exception;

/**
 * Хвърля се когато търсеният ресурс не е намерен.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String entityName, Long id) {
        super(entityName + " с ID " + id + " не е намерен/а");
    }
}
