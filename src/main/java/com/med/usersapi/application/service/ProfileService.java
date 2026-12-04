package com.med.usersapi.application.service;

import com.med.usersapi.application.port.in.GetProfileUseCase;
import com.med.usersapi.application.port.out.UserRepositoryPort;
import com.med.usersapi.domain.exception.ProfileAccessDeniedException;
import com.med.usersapi.domain.exception.UserNotFoundException;
import com.med.usersapi.domain.model.User;

public class ProfileService implements GetProfileUseCase {

    private final UserRepositoryPort repository;

    public ProfileService(UserRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public User getMyProfile(String email) {
        return repository.findByEmail(email).orElseThrow(() -> new UserNotFoundException(email));
    }

    @Override
    public User getProfile(String requesterEmail, String username) {
        User requester = getMyProfile(requesterEmail);
        // Contrôle d'accès avant la recherche : un non-admin ne peut pas sonder l'existence d'autres comptes.
        if (!requester.canViewProfileOf(username)) {
            throw new ProfileAccessDeniedException();
        }
        return repository.findByUsername(username).orElseThrow(() -> new UserNotFoundException(username));
    }
}
