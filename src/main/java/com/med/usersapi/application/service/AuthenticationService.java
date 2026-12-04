package com.med.usersapi.application.service;

import com.med.usersapi.application.port.in.AuthenticateUseCase;
import com.med.usersapi.application.port.out.PasswordEncoderPort;
import com.med.usersapi.application.port.out.TokenProviderPort;
import com.med.usersapi.application.port.out.UserRepositoryPort;
import com.med.usersapi.domain.exception.InvalidCredentialsException;
import com.med.usersapi.domain.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AuthenticationService implements AuthenticateUseCase {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationService.class);

    private final UserRepositoryPort repository;
    private final PasswordEncoderPort passwordEncoder;
    private final TokenProviderPort tokenProvider;

    public AuthenticationService(UserRepositoryPort repository, PasswordEncoderPort passwordEncoder,
                                 TokenProviderPort tokenProvider) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    @Override
    public String authenticate(String login, String rawPassword) {
        if (login == null || login.isBlank() || rawPassword == null) {
            log.warn("Authentification refusée : identifiant ou mot de passe absent");
            throw new InvalidCredentialsException();
        }
        User user = repository.findByUsernameOrEmail(login.trim()).orElseThrow(() -> {
            log.warn("Authentification refusée : identifiant inconnu '{}'", login.trim());
            return new InvalidCredentialsException();
        });
        if (!passwordEncoder.matches(rawPassword, user.password())) {
            log.warn("Authentification refusée : mot de passe incorrect pour username={}", user.username());
            throw new InvalidCredentialsException();
        }
        String token = tokenProvider.generateToken(user);
        log.info("Authentification réussie : username={}, email={}, rôle={}", user.username(), user.email(),
                user.role().value());
        return token;
    }
}
