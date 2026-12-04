package com.med.usersapi.infrastructure.adapter.in.web;

import com.med.usersapi.application.dto.ImportReport;
import com.med.usersapi.application.port.in.GenerateUsersUseCase;
import com.med.usersapi.application.port.in.GetProfileUseCase;
import com.med.usersapi.application.port.in.ImportUsersUseCase;
import com.med.usersapi.domain.exception.InvalidRequestException;
import com.med.usersapi.domain.model.User;
import com.med.usersapi.infrastructure.adapter.in.web.dto.ErrorResponse;
import com.med.usersapi.infrastructure.adapter.in.web.dto.ImportResponse;
import com.med.usersapi.infrastructure.adapter.in.web.dto.ProfileResponse;
import com.med.usersapi.infrastructure.adapter.in.web.dto.UserFileDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Utilisateurs", description = "Génération, import et consultation des profils")
public class UserController {

    private static final TypeReference<List<UserFileDto>> USER_LIST = new TypeReference<>() { };

    private final GenerateUsersUseCase generateUsers;
    private final ImportUsersUseCase importUsers;
    private final GetProfileUseCase getProfile;
    private final ObjectMapper objectMapper;

    public UserController(GenerateUsersUseCase generateUsers, ImportUsersUseCase importUsers,
                          GetProfileUseCase getProfile, ObjectMapper objectMapper) {
        this.generateUsers = generateUsers;
        this.importUsers = importUsers;
        this.getProfile = getProfile;
        this.objectMapper = objectMapper;
    }

    @Operation(summary = "Générer un fichier JSON d'utilisateurs",
            description = "Déclenche le téléchargement d'un fichier users.json contenant `count` utilisateurs réalistes.")
    @ApiResponse(responseCode = "200", description = "Fichier JSON en pièce jointe",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    array = @ArraySchema(schema = @Schema(implementation = UserFileDto.class))))
    @ApiResponse(responseCode = "400", description = "count invalide",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping(value = "/generate", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<UserFileDto>> generate(
            @Parameter(description = "Nombre d'utilisateurs à générer", example = "100")
            @RequestParam int count) {
        List<UserFileDto> users = generateUsers.generate(count).stream().map(UserWebMapper::toFileDto).toList();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("users.json").build().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .body(users);
    }

    @Operation(summary = "Importer un fichier JSON d'utilisateurs",
            description = "Importe le fichier généré par /generate. Les doublons (email ou username) sont ignorés "
                    + "et les mots de passe sont encodés en BCrypt.")
    @ApiResponse(responseCode = "200", description = "Bilan de l'import")
    @ApiResponse(responseCode = "400", description = "Fichier absent ou JSON invalide",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping(value = "/batch", consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ImportResponse batch(
            @Parameter(description = "Fichier JSON généré par /api/users/generate")
            @RequestPart("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new InvalidRequestException("Le fichier est vide");
        }
        List<User> users = readUsers(file).stream().map(UserWebMapper::toDomain).toList();
        ImportReport report = importUsers.importUsers(users);
        return new ImportResponse(report.total(), report.imported(), report.notImported());
    }

    @Operation(summary = "Consulter mon profil", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Profil de l'utilisateur connecté")
    @ApiResponse(responseCode = "401", description = "Jeton absent ou invalide",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping(value = "/me", produces = MediaType.APPLICATION_JSON_VALUE)
    public ProfileResponse me(@Parameter(hidden = true) Authentication authentication) {
        return UserWebMapper.toProfile(getProfile.getMyProfile(authentication.getName()));
    }

    @Operation(summary = "Consulter le profil d'un utilisateur",
            description = "Un administrateur peut consulter n'importe quel profil ; un utilisateur seulement le sien.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Profil demandé")
    @ApiResponse(responseCode = "401", description = "Jeton absent ou invalide",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Accès réservé aux administrateurs",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Utilisateur introuvable",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping(value = "/{username}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ProfileResponse byUsername(@PathVariable String username,
                                      @Parameter(hidden = true) Authentication authentication) {
        return UserWebMapper.toProfile(getProfile.getProfile(authentication.getName(), username));
    }

    private List<UserFileDto> readUsers(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            return objectMapper.readValue(in, USER_LIST);
        } catch (JacksonException | IOException e) {
            throw new InvalidRequestException("Le fichier doit contenir un tableau JSON d'utilisateurs valide");
        }
    }
}
