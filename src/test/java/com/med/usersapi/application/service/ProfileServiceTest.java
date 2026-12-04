package com.med.usersapi.application.service;

import com.med.usersapi.application.port.out.UserRepositoryPort;
import com.med.usersapi.domain.exception.ProfileAccessDeniedException;
import com.med.usersapi.domain.exception.UserNotFoundException;
import com.med.usersapi.domain.model.Role;
import com.med.usersapi.domain.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.med.usersapi.TestUsers.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock
    UserRepositoryPort repository;

    ProfileService service;
    final User admin = user("admin1", "admin@gmail.com", "h", Role.ADMIN);
    final User bob = user("bob", "bob@gmail.com", "h", Role.USER);

    @BeforeEach
    void setUp() {
        service = new ProfileService(repository);
    }

    @Test
    void returnsMyProfile() {
        when(repository.findByEmail("bob@gmail.com")).thenReturn(Optional.of(bob));
        assertThat(service.getMyProfile("bob@gmail.com")).isEqualTo(bob);
    }

    @Test
    void adminCanReadAnotherProfile() {
        when(repository.findByEmail("admin@gmail.com")).thenReturn(Optional.of(admin));
        when(repository.findByUsername("bob")).thenReturn(Optional.of(bob));
        assertThat(service.getProfile("admin@gmail.com", "bob")).isEqualTo(bob);
    }

    @Test
    void userCanReadOwnProfileByUsername() {
        when(repository.findByEmail("bob@gmail.com")).thenReturn(Optional.of(bob));
        when(repository.findByUsername("bob")).thenReturn(Optional.of(bob));
        assertThat(service.getProfile("bob@gmail.com", "bob")).isEqualTo(bob);
    }

    @Test
    void userCannotReadAnotherProfile() {
        when(repository.findByEmail("bob@gmail.com")).thenReturn(Optional.of(bob));
        assertThatThrownBy(() -> service.getProfile("bob@gmail.com", "admin1"))
                .isInstanceOf(ProfileAccessDeniedException.class);
        verify(repository, never()).findByUsername(anyString());
    }

    @Test
    void adminGetsNotFoundForUnknownUsername() {
        when(repository.findByEmail("admin@gmail.com")).thenReturn(Optional.of(admin));
        when(repository.findByUsername("ghost")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getProfile("admin@gmail.com", "ghost"))
                .isInstanceOf(UserNotFoundException.class);
    }
}
