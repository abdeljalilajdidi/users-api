package com.med.usersapi.domain.exception;

/** Exception de base des erreurs métier. */
public abstract class DomainException extends RuntimeException {

    protected DomainException(String message) {
        super(message);
    }
}
