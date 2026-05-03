package com.icesi.activity.exception;
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) { super(message); }
    public ResourceNotFoundException(String entity, Long id) {
        super(entity + " con id " + id + " no encontrado");
    }
}