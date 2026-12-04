package com.med.usersapi.domain.exception;

/** Identifiant inconnu ou mot de passe erroné (même message dans les deux cas). */
public class InvalidCredentialsException extends DomainException {

    public InvalidCredentialsException() {
        super("Identifiant ou mot de passe incorrect");
    }
}
