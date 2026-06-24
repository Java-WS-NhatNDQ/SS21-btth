package com.re.btth.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resourceName, Object fieldValue) {
        super(resourceName + " not found with value: " + fieldValue);
    }
}
