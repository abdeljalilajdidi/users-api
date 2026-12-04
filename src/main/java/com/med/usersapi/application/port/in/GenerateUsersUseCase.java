package com.med.usersapi.application.port.in;

import com.med.usersapi.domain.model.User;

import java.util.List;

public interface GenerateUsersUseCase {

    /** Génère {@code count} utilisateurs réalistes, avec username et email uniques dans le lot. */
    List<User> generate(int count);
}
