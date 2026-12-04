package com.med.usersapi.infrastructure.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record AuthRequest(
        @Schema(description = "Username ou email", example = "jean.dupont42")
        @NotBlank String username,
        @NotBlank String password) {
}
