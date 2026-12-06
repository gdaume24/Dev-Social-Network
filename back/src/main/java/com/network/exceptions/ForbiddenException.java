package com.network.exceptions;

/** Levée quand l'utilisateur est connecté mais n'a pas le droit d'agir sur la ressource (HTTP 403). */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
