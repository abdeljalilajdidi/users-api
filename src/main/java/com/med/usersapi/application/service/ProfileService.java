package com.med.usersapi.application.service;

import com.med.usersapi.application.port.in.GetProfileUseCase;
import com.med.usersapi.application.port.out.UserRepositoryPort;
import com.med.usersapi.domain.exception.ProfileAccessDeniedException;
import com.med.usersapi.domain.exception.UserNotFoundException;
import com.med.usersapi.domain.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ProfileService implements GetProfileUseCase {

    private static final Logger log = LoggerFactory.getLogger(ProfileService.class);

    private final UserRepositoryPort repository;

    public ProfileService(UserRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public User getMyProfile(String email) {
        User user = findRequester(email);
        log.info("Consultation de son propre profil : username={}", user.username());
        return user;
    }

    @Override
    public User getProfile(String requesterEmail, String username) {
        User requester = findRequester(requesterEmail);
        // Contrôle d'accès avant la recherche : un non-admin ne peut pas sonder l'existence d'autres comptes.
        if (!requester.canViewProfileOf(username)) {
            log.warn("Accès refusé : {} (rôle {}) a tenté de consulter le profil de '{}'",
                    requester.username(), requester.role().value(), username);
            throw new ProfileAccessDeniedException();
        }
        User target = repository.findByUsername(username).orElseThrow(() -> {
            log.warn("Profil introuvable : '{}' demandé par {}", username, requester.username());
            return new UserNotFoundException(username);
        });
        log.info("Consultation du profil de '{}' par {} (rôle {})", username, requester.username(),
                requester.role().value());
        return target;
    }

    private User findRequester(String email) {
        return repository.findByEmail(email).orElseThrow(() -> {
            log.warn("Utilisateur du jeton introuvable : {}", email);
            return new UserNotFoundException(email);
        });
    }
}
