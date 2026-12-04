package com.med.usersapi.application.port.out;

import com.med.usersapi.domain.model.User;

import java.util.Optional;

public interface TokenProviderPort {

    /** Génère un jeton signé contenant l'email de l'utilisateur. */
    String generateToken(User user);

    /** Retourne l'email contenu dans un jeton valide, vide si le jeton est invalide ou expiré. */
    Optional<String> extractEmail(String token);
}
