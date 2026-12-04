package com.med.usersapi.infrastructure.adapter.in.web;

import com.med.usersapi.application.port.in.AuthenticateUseCase;
import com.med.usersapi.infrastructure.adapter.in.web.dto.AuthRequest;
import com.med.usersapi.infrastructure.adapter.in.web.dto.AuthResponse;
import com.med.usersapi.infrastructure.adapter.in.web.dto.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentification")
public class AuthController {

    private final AuthenticateUseCase authenticate;

    public AuthController(AuthenticateUseCase authenticate) {
        this.authenticate = authenticate;
    }

    @Operation(summary = "Se connecter et obtenir un JWT",
            description = "Le champ username accepte le username ou l'email. Le jeton retourné contient l'email.")
    @ApiResponse(responseCode = "200", description = "Jeton d'accès")
    @ApiResponse(responseCode = "401", description = "Identifiants incorrects",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public AuthResponse login(@Valid @RequestBody AuthRequest request) {
        return new AuthResponse(authenticate.authenticate(request.username(), request.password()));
    }
}
