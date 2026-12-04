package com.med.usersapi.domain.model;

import java.time.LocalDate;

/**
 * Utilisateur du domaine. Objet immuable, indépendant de tout framework.
 *
 * @param password mot de passe : en clair à la génération / lecture du fichier, encodé une fois persisté.
 */
public record User(
        Long id,
        String firstName,
        String lastName,
        LocalDate birthDate,
        String city,
        String country,
        String avatar,
        String company,
        String jobPosition,
        String mobile,
        String username,
        String email,
        String password,
        Role role) {

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    /**
     * Règle métier : un administrateur peut consulter n'importe quel profil,
     * un utilisateur standard uniquement le sien.
     */
    public boolean canViewProfileOf(String targetUsername) {
        return isAdmin() || (username != null && username.equals(targetUsername));
    }

    public User withPassword(String newPassword) {
        return new User(id, firstName, lastName, birthDate, city, country, avatar, company,
                jobPosition, mobile, username, email, newPassword, role);
    }
}
