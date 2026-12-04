package com.med.usersapi.domain;

import com.med.usersapi.domain.model.Role;
import com.med.usersapi.domain.model.User;
import org.junit.jupiter.api.Test;

import static com.med.usersapi.TestUsers.user;
import static org.assertj.core.api.Assertions.assertThat;

class UserTest {

    @Test
    void adminCanViewAnyProfile() {
        User admin = user("alice", "alice@gmail.com", "x", Role.ADMIN);
        assertThat(admin.canViewProfileOf("bob")).isTrue();
        assertThat(admin.canViewProfileOf("alice")).isTrue();
    }

    @Test
    void userCanOnlyViewOwnProfile() {
        User bob = user("bob", "bob@gmail.com", "x", Role.USER);
        assertThat(bob.canViewProfileOf("bob")).isTrue();
        assertThat(bob.canViewProfileOf("alice")).isFalse();
    }

    @Test
    void roleIsParsedCaseInsensitively() {
        assertThat(Role.fromValue("admin")).contains(Role.ADMIN);
        assertThat(Role.fromValue("USER")).contains(Role.USER);
        assertThat(Role.fromValue("root")).isEmpty();
        assertThat(Role.fromValue(null)).isEmpty();
        assertThat(Role.ADMIN.value()).isEqualTo("admin");
    }
}
