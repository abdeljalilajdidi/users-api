package com.med.usersapi.application.service;

import com.med.usersapi.application.port.in.AuthenticateUseCase;
import com.med.usersapi.application.port.out.PasswordEncoderPort;
import com.med.usersapi.application.port.out.TokenProviderPort;
import com.med.usersapi.application.port.out.UserRepositoryPort;
import com.med.usersapi.domain.exception.InvalidCredentialsException;
import com.med.usersapi.domain.model.User;

public class AuthenticationService implements AuthenticateUseCase {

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
            throw new InvalidCredentialsException();
        }
        User user = repository.findByUsernameOrEmail(login.trim())
                .orElseThrow(InvalidCredentialsException::new);
        if (!passwordEncoder.matches(rawPassword, user.password())) {
            throw new InvalidCredentialsException();
        }
        return tokenProvider.generateToken(user);
    }
}
