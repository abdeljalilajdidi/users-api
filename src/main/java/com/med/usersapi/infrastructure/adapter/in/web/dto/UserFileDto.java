package com.med.usersapi.infrastructure.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

/** Format d'un utilisateur dans le fichier JSON généré puis importé. */
@Schema(description = "Utilisateur tel qu'il apparaît dans le fichier JSON")
public record UserFileDto(
        String firstName,
        String lastName,
        @Schema(type = "string", format = "date", example = "1988-04-21") LocalDate birthDate,
        String city,
        @Schema(description = "Code pays ISO2", example = "FR") String country,
        String avatar,
        String company,
        String jobPosition,
        String mobile,
        String username,
        String email,
        @Schema(description = "Mot de passe en clair, 6 à 10 caractères") String password,
        @Schema(allowableValues = {"admin", "user"}) String role) {
}
