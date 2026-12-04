package com.med.usersapi.application.service;

import com.med.usersapi.application.dto.ImportReport;
import com.med.usersapi.application.port.in.ImportUsersUseCase;
import com.med.usersapi.application.port.out.PasswordEncoderPort;
import com.med.usersapi.application.port.out.UserRepositoryPort;
import com.med.usersapi.domain.model.User;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

public class ImportUsersService implements ImportUsersUseCase {

    private static final Logger log = LoggerFactory.getLogger(ImportUsersService.class);

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final UserRepositoryPort repository;
    private final PasswordEncoderPort passwordEncoder;

    public ImportUsersService(UserRepositoryPort repository, PasswordEncoderPort passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public ImportReport importUsers(List<User> users) {
        int total = users.size();
        int imported = 0;
        int duplicates = 0;
        int invalid = 0;
        int line = 0;
        log.info("Import démarré : {} enregistrement(s) reçu(s)", total);
        // Doublons à l'intérieur du fichier lui-même
        Set<String> seenUsernames = new HashSet<>();
        Set<String> seenEmails = new HashSet<>();

        for (User user : users) {
            line++;
            String reason = invalidReason(user);
            if (reason != null) {
                invalid++;
                log.warn("Import - enregistrement #{} rejeté : {}", line, reason);
                continue;
            }
            String email = user.email().trim().toLowerCase(Locale.ROOT);
            String username = user.username().trim();
            boolean duplicateInFile = !seenEmails.add(email) | !seenUsernames.add(username.toLowerCase(Locale.ROOT));
            if (duplicateInFile) {
                duplicates++;
                log.warn("Import - enregistrement #{} rejeté : doublon dans le fichier (username={}, email={})",
                        line, username, email);
                continue;
            }
            if (repository.existsByEmail(email) || repository.existsByUsername(username)) {
                duplicates++;
                log.warn("Import - enregistrement #{} rejeté : déjà présent en base (username={}, email={})",
                        line, username, email);
                continue;
            }
            User toSave = new User(null, user.firstName(), user.lastName(), user.birthDate(), user.city(),
                    user.country(), user.avatar(), user.company(), user.jobPosition(), user.mobile(),
                    username, email, passwordEncoder.encode(user.password()), user.role());
            repository.save(toSave);
            imported++;
            log.debug("Import - enregistrement #{} importé : username={}, rôle={}", line, username, user.role().value());
        }
        log.info("Import terminé : total={}, importés={}, non importés={} (doublons={}, invalides={})",
                total, imported, total - imported, duplicates, invalid);
        return new ImportReport(total, imported, total - imported);
    }

    /** Retourne la raison du rejet, ou {@code null} si l'enregistrement est valide. */
    private static String invalidReason(User user) {
        if (user == null) {
            return "enregistrement vide";
        }
        if (!isNotBlank(user.username())) {
            return "username manquant";
        }
        if (!isNotBlank(user.email()) || !EMAIL.matcher(user.email().trim()).matches()) {
            return "email manquant ou invalide (username=" + user.username() + ")";
        }
        if (!isNotBlank(user.password())) {
            return "mot de passe manquant (username=" + user.username() + ")";
        }
        if (user.role() == null) {
            return "rôle absent ou inconnu (username=" + user.username() + ")";
        }
        return null;
    }

    private static boolean isNotBlank(String value) {
        return value != null && !value.isBlank();
    }
}
