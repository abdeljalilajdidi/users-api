package com.med.usersapi.infrastructure.adapter.in.web.dto;

import java.time.LocalDate;

/** Profil renvoyé par l'API : ne contient jamais le mot de passe. */
public record ProfileResponse(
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
        String role) {
}
