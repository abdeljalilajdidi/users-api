package com.med.usersapi.application.service;

import com.med.usersapi.application.dto.ImportReport;
import com.med.usersapi.application.port.out.PasswordEncoderPort;
import com.med.usersapi.application.port.out.UserRepositoryPort;
import com.med.usersapi.domain.model.Role;
import com.med.usersapi.domain.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.List;

import static com.med.usersapi.TestUsers.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ImportUsersServiceTest {

    @Mock
    UserRepositoryPort repository;
    @Mock
    PasswordEncoderPort encoder;

    ImportUsersService service;

    @BeforeEach
    void setUp() {
        service = new ImportUsersService(repository, encoder);
        when(encoder.encode(anyString())).thenAnswer(inv -> "{bcrypt}" + inv.getArgument(0));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void importsAllNewUsersWithEncodedPassword() {
        ImportReport report = service.importUsers(List.of(
                user("alice", "alice@gmail.com", "pass123", Role.ADMIN),
                user("bob", "bob@gmail.com", "pass456", Role.USER)));

        assertThat(report).isEqualTo(new ImportReport(2, 2, 0));
        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(repository, times(2)).save(saved.capture());
        assertThat(saved.getAllValues()).extracting(User::password)
                .containsExactly("{bcrypt}pass123", "{bcrypt}pass456")
                .doesNotContain("pass123", "pass456");
    }

    @Test
    void skipsUsersAlreadyInDatabase() {
        when(repository.existsByEmail("alice@gmail.com")).thenReturn(true);
        when(repository.existsByUsername("bob")).thenReturn(true);

        ImportReport report = service.importUsers(List.of(
                user("alice2", "alice@gmail.com", "pass123", Role.USER),
                user("bob", "bob2@gmail.com", "pass123", Role.USER),
                user("carol", "carol@gmail.com", "pass123", Role.USER)));

        assertThat(report).isEqualTo(new ImportReport(3, 1, 2));
    }

    @Test
    void skipsDuplicatesInsideTheFile() {
        ImportReport report = service.importUsers(List.of(
                user("alice", "alice@gmail.com", "pass123", Role.USER),
                user("alice", "other@gmail.com", "pass123", Role.USER),
                user("bob", "ALICE@gmail.com", "pass123", Role.USER)));

        assertThat(report).isEqualTo(new ImportReport(3, 1, 2));
    }

    @Test
    void skipsInvalidRecords() {
        ImportReport report = service.importUsers(Arrays.asList(
                null,
                user("", "a@gmail.com", "pass123", Role.USER),
                user("b", "not-an-email", "pass123", Role.USER),
                user("c", "c@gmail.com", "", Role.USER),
                user("d", "d@gmail.com", "pass123", null)));

        assertThat(report).isEqualTo(new ImportReport(5, 0, 5));
        verify(repository, never()).save(any());
    }
}
