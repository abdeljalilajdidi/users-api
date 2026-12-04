package com.med.usersapi.infrastructure.adapter.out.persistence;

import com.med.usersapi.domain.model.Role;
import com.med.usersapi.domain.model.User;

final class UserEntityMapper {

    private UserEntityMapper() {
    }

    static UserEntity toEntity(User user) {
        return new UserEntity(user.id(), user.firstName(), user.lastName(), user.birthDate(), user.city(),
                user.country(), user.avatar(), user.company(), user.jobPosition(), user.mobile(),
                user.username(), user.email(), user.password(),
                UserEntity.RoleColumn.valueOf(user.role().name()));
    }

    static User toDomain(UserEntity e) {
        return new User(e.getId(), e.getFirstName(), e.getLastName(), e.getBirthDate(), e.getCity(),
                e.getCountry(), e.getAvatar(), e.getCompany(), e.getJobPosition(), e.getMobile(),
                e.getUsername(), e.getEmail(), e.getPassword(), Role.valueOf(e.getRole().name()));
    }
}
