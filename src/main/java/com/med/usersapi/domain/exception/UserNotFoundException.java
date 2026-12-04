package com.med.usersapi.domain.exception;

public class UserNotFoundException extends DomainException {

    public UserNotFoundException(String identifier) {
        super("Utilisateur introuvable : " + identifier);
    }
}
