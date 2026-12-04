package com.med.usersapi.application.service;

import com.med.usersapi.application.dto.ImportReport;
import com.med.usersapi.application.port.in.ImportUsersUseCase;
import com.med.usersapi.application.port.out.PasswordEncoderPort;
import com.med.usersapi.application.port.out.UserRepositoryPort;
import com.med.usersapi.domain.model.User;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

public class ImportUsersService implements ImportUsersUseCase {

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
        // Doublons à l'intérieur du fichier lui-même
        Set<String> seenUsernames = new HashSet<>();
        Set<String> seenEmails = new HashSet<>();

        for (User user : users) {
            if (!isValid(user)) {
                continue;
            }
            String email = user.email().trim().toLowerCase(Locale.ROOT);
            String username = user.username().trim();
            boolean duplicateInFile = !seenEmails.add(email) | !seenUsernames.add(username.toLowerCase(Locale.ROOT));
            if (duplicateInFile || repository.existsByEmail(email) || repository.existsByUsername(username)) {
                continue;
            }
            User toSave = new User(null, user.firstName(), user.lastName(), user.birthDate(), user.city(),
                    user.country(), user.avatar(), user.company(), user.jobPosition(), user.mobile(),
                    username, email, passwordEncoder.encode(user.password()), user.role());
            repository.save(toSave);
            imported++;
        }
        return new ImportReport(total, imported, total - imported);
    }

    private static boolean isValid(User user) {
        return user != null
                && isNotBlank(user.username())
                && isNotBlank(user.email()) && EMAIL.matcher(user.email().trim()).matches()
                && isNotBlank(user.password())
                && user.role() != null;
    }

    private static boolean isNotBlank(String value) {
        return value != null && !value.isBlank();
    }
}
