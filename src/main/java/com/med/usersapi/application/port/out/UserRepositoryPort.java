package com.med.usersapi.application.port.out;

import com.med.usersapi.domain.model.User;

import java.util.Optional;

public interface UserRepositoryPort {

    User save(User user);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    Optional<User> findByEmail(String email);

    Optional<User> findByUsername(String username);

    /** Recherche par username ou par email. */
    Optional<User> findByUsernameOrEmail(String login);
}
