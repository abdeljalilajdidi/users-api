package com.med.usersapi.application.service;

import com.med.usersapi.application.port.out.PasswordEncoderPort;
import com.med.usersapi.application.port.out.TokenProviderPort;
import com.med.usersapi.application.port.out.UserRepositoryPort;
import com.med.usersapi.domain.exception.InvalidCredentialsException;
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
class AuthenticationServiceTest {

    @Mock
    UserRepositoryPort repository;
    @Mock
    PasswordEncoderPort encoder;
    @Mock
    TokenProviderPort tokenProvider;

    AuthenticationService service;
    final User alice = user("alice", "alice@gmail.com", "hashed", Role.USER);

    @BeforeEach
    void setUp() {
        service = new AuthenticationService(repository, encoder, tokenProvider);
    }

    @Test
    void returnsTokenWhenLoggingInWithUsername() {
        when(repository.findByUsernameOrEmail("alice")).thenReturn(Optional.of(alice));
        when(encoder.matches("secret", "hashed")).thenReturn(true);
        when(tokenProvider.generateToken(alice)).thenReturn("jwt");

        assertThat(service.authenticate("alice", "secret")).isEqualTo("jwt");
    }

    @Test
    void returnsTokenWhenLoggingInWithEmail() {
        when(repository.findByUsernameOrEmail("alice@gmail.com")).thenReturn(Optional.of(alice));
        when(encoder.matches("secret", "hashed")).thenReturn(true);
        when(tokenProvider.generateToken(alice)).thenReturn("jwt");

        assertThat(service.authenticate("alice@gmail.com", "secret")).isEqualTo("jwt");
    }

    @Test
    void rejectsWrongPassword() {
        when(repository.findByUsernameOrEmail("alice")).thenReturn(Optional.of(alice));
        when(encoder.matches("wrong", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> service.authenticate("alice", "wrong"))
                .isInstanceOf(InvalidCredentialsException.class);
        verify(tokenProvider, never()).generateToken(alice);
    }

    @Test
    void rejectsUnknownUser() {
        when(repository.findByUsernameOrEmail(anyString())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.authenticate("ghost", "secret"))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}
