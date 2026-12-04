package com.med.usersapi.application.port.in;

import com.med.usersapi.domain.model.User;

public interface GetProfileUseCase {

    /** Profil de l'utilisateur connecté, identifié par l'email porté par son JWT. */
    User getMyProfile(String email);

    /** Profil d'un utilisateur donné, si le demandeur y a droit (admin ou lui-même). */
    User getProfile(String requesterEmail, String username);
}
