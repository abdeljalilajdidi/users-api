package com.med.usersapi.infrastructure.adapter.in.web;

import com.med.usersapi.domain.model.Role;
import com.med.usersapi.domain.model.User;
import com.med.usersapi.infrastructure.adapter.in.web.dto.ProfileResponse;
import com.med.usersapi.infrastructure.adapter.in.web.dto.UserFileDto;

final class UserWebMapper {

    private UserWebMapper() {
    }

    static UserFileDto toFileDto(User u) {
        return new UserFileDto(u.firstName(), u.lastName(), u.birthDate(), u.city(), u.country(), u.avatar(),
                u.company(), u.jobPosition(), u.mobile(), u.username(), u.email(), u.password(), u.role().value());
    }

    /** Un rôle inconnu donne {@code null} : l'enregistrement sera compté comme non importé. */
    static User toDomain(UserFileDto d) {
        if (d == null) {
            return null;
        }
        return new User(null, d.firstName(), d.lastName(), d.birthDate(), d.city(), d.country(), d.avatar(),
                d.company(), d.jobPosition(), d.mobile(), d.username(), d.email(), d.password(),
                Role.fromValue(d.role()).orElse(null));
    }

    static ProfileResponse toProfile(User u) {
        return new ProfileResponse(u.id(), u.firstName(), u.lastName(), u.birthDate(), u.city(), u.country(),
                u.avatar(), u.company(), u.jobPosition(), u.mobile(), u.username(), u.email(), u.role().value());
    }
}
