package com.med.usersapi.infrastructure.adapter.out.persistence;

import com.med.usersapi.application.port.out.UserRepositoryPort;
import com.med.usersapi.domain.model.User;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Adaptateur sortant : implémente le port de persistance avec Spring Data JPA (base H2). */
@Component
public class UserPersistenceAdapter implements UserRepositoryPort {

    private final SpringDataUserRepository repository;

    public UserPersistenceAdapter(SpringDataUserRepository repository) {
        this.repository = repository;
    }

    @Override
    public User save(User user) {
        return UserEntityMapper.toDomain(repository.save(UserEntityMapper.toEntity(user)));
    }

    @Override
    public boolean existsByEmail(String email) {
        return repository.existsByEmailIgnoreCase(email);
    }

    @Override
    public boolean existsByUsername(String username) {
        return repository.existsByUsernameIgnoreCase(username);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return repository.findByEmailIgnoreCase(email).map(UserEntityMapper::toDomain);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return repository.findByUsername(username).map(UserEntityMapper::toDomain);
    }

    @Override
    public Optional<User> findByUsernameOrEmail(String login) {
        return repository.findFirstByUsernameOrEmailIgnoreCase(login, login).map(UserEntityMapper::toDomain);
    }
}
