package com.med.usersapi.application.service;

import com.med.usersapi.application.port.in.GenerateUsersUseCase;
import com.med.usersapi.application.port.out.FakeUserGeneratorPort;
import com.med.usersapi.domain.exception.InvalidRequestException;
import com.med.usersapi.domain.model.User;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class GenerateUsersService implements GenerateUsersUseCase {

    /** Nombre maximal de tentatives par utilisateur pour obtenir un username et un email uniques. */
    private static final Logger log = LoggerFactory.getLogger(GenerateUsersService.class);

    private static final int MAX_ATTEMPTS_PER_USER = 20;

    private final FakeUserGeneratorPort generator;
    private final int maxCount;

    public GenerateUsersService(FakeUserGeneratorPort generator, int maxCount) {
        this.generator = generator;
        this.maxCount = maxCount;
    }

    @Override
    public List<User> generate(int count) {
        log.info("Génération de {} utilisateurs demandée", count);
        if (count < 1 || count > maxCount) {
            log.warn("Génération refusée : count={} hors bornes [1, {}]", count, maxCount);
            throw new InvalidRequestException("Le paramètre count doit être compris entre 1 et " + maxCount);
        }
        long start = System.currentTimeMillis();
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
            if (usernames.contains(username) || emails.contains(email)) {
                log.debug("Candidat ignoré (username ou email déjà généré) : {}", candidate.username());
            } else {
                usernames.add(username);
                emails.add(email);
                users.add(candidate);
            }
        }
        long admins = users.stream().filter(User::isAdmin).count();
        log.info("{} utilisateurs générés en {} ms ({} admin, {} user)", users.size(),
                System.currentTimeMillis() - start, admins, users.size() - admins);
        return users;
    }
}
