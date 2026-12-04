package com.med.usersapi;

import com.med.usersapi.domain.model.Role;
import com.med.usersapi.domain.model.User;

import java.time.LocalDate;

public final class TestUsers {

    private TestUsers() {
    }

    public static User user(String username, String email, String password, Role role) {
        return new User(null, "Camille", "Lefèvre", LocalDate.of(1990, 5, 12), "Lyon", "FR",
                "https://i.pravatar.cc/300?u=" + username, "Dubois et Fils", "Product Manager",
                "06 12 34 56 78", username, email, password, role);
    }
}
