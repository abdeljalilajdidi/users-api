package com.med.usersapi.domain.exception;

/** Paramètre ou contenu de requête invalide (ex : count hors bornes, fichier illisible). */
public class InvalidRequestException extends DomainException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
