package com.med.usersapi.domain.model;

import java.util.Locale;
import java.util.Optional;

/**
 * Rôle d'un utilisateur. Sérialisé en minuscules ("user" / "admin") dans les échanges JSON.
 */
public enum Role {
    USER,
    ADMIN;

    public String value() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Convertit une valeur textuelle ("user", "ADMIN", ...) en rôle ; vide si la valeur est inconnue. */
    public static Optional<Role> fromValue(String value) {
        if (value == null) {
            return Optional.empty();
        }
        for (Role role : values()) {
            if (role.name().equalsIgnoreCase(value.trim())) {
                return Optional.of(role);
            }
        }
        return Optional.empty();
    }
}
