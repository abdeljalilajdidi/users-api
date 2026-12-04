package com.med.usersapi.application.port.in;

public interface AuthenticateUseCase {

    /**
     * Authentifie un utilisateur.
     *
     * @param login username ou email
     * @return le jeton JWT d'accès
     */
    String authenticate(String login, String rawPassword);
}
