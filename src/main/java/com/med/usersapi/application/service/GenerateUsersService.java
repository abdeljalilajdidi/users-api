package com.med.usersapi.application.service;

import com.med.usersapi.application.port.in.GenerateUsersUseCase;
import com.med.usersapi.application.port.out.FakeUserGeneratorPort;
import com.med.usersapi.domain.exception.InvalidRequestException;
import com.med.usersapi.domain.model.User;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class GenerateUsersService implements GenerateUsersUseCase {

    /** Nombre maximal de tentatives par utilisateur pour obtenir un username et un email uniques. */
    private static final int MAX_ATTEMPTS_PER_USER = 20;

    private final FakeUserGeneratorPort generator;
    private final int maxCount;

    public GenerateUsersService(FakeUserGeneratorPort generator, int maxCount) {
        this.generator = generator;
        this.maxCount = maxCount;
    }

    @Override
    public List<User> generate(int count) {
        if (count < 1 || count > maxCount) {
            throw new InvalidRequestException("Le paramètre count doit être compris entre 1 et " + maxCount);
        }
        List<User> users = new ArrayList<>(count);
        Set<String> usernames = new HashSet<>();
        Set<String> emails = new HashSet<>();
        int attempts = 0;
        int maxAttempts = count * MAX_ATTEMPTS_PER_USER;
        while (users.size() < count) {
            if (++attempts > maxAttempts) {
                throw new IllegalStateException("Impossible de générer " + count + " utilisateurs uniques");
            }
            User candidate = generator.generate();
            String username = candidate.username().toLowerCase(Locale.ROOT);
            String email = candidate.email().toLowerCase(Locale.ROOT);
            if (!usernames.contains(username) && !emails.contains(email)) {
                usernames.add(username);
                emails.add(email);
                users.add(candidate);
            }
        }
        return users;
    }
}
