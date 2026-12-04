package com.med.usersapi.domain.exception;

/** Un utilisateur non administrateur tente de consulter le profil d'un autre utilisateur. */
public class ProfileAccessDeniedException extends DomainException {

    public ProfileAccessDeniedException() {
        super("Accès refusé : seul un administrateur peut consulter le profil d'un autre utilisateur");
    }
}
