package com.med.usersapi.infrastructure.adapter.in.web;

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


    static ProfileResponse toProfile(User u) {
        return new ProfileResponse(u.id(), u.firstName(), u.lastName(), u.birthDate(), u.city(), u.country(),
                u.avatar(), u.company(), u.jobPosition(), u.mobile(), u.username(), u.email(), u.role().value());
    }
}
