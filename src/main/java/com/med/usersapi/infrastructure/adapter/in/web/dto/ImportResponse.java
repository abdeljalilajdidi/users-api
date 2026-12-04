package com.med.usersapi.infrastructure.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Bilan de l'import")
public record ImportResponse(
        @Schema(description = "Nombre total d'enregistrements dans le fichier") int total,
        @Schema(description = "Nombre d'utilisateurs importés avec succès") int imported,
        @Schema(description = "Nombre d'enregistrements non importés (doublons ou invalides)") int notImported) {
}
