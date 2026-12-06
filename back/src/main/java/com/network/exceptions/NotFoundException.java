package com.network.exceptions;

/** Levée quand la ressource demandée n'existe pas (HTTP 404). */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
