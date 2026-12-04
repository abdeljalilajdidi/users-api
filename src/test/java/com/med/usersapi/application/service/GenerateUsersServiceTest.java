package com.med.usersapi.application.service;

import com.med.usersapi.application.port.out.FakeUserGeneratorPort;
import com.med.usersapi.domain.exception.InvalidRequestException;
import com.med.usersapi.domain.model.Role;
import com.med.usersapi.domain.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.med.usersapi.TestUsers.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GenerateUsersServiceTest {

    @Mock
    FakeUserGeneratorPort generator;

    @Test
    void generatesRequestedNumberOfUsers() {
        when(generator.generate()).thenReturn(
                user("a", "a@gmail.com", "secret1", Role.USER),
                user("b", "b@gmail.com", "secret2", Role.ADMIN),
                user("c", "c@gmail.com", "secret3", Role.USER));

        List<User> users = new GenerateUsersService(generator, 100).generate(3);

        assertThat(users).extracting(User::username).containsExactly("a", "b", "c");
    }

    @Test
    void skipsCandidatesWithDuplicateUsernameOrEmail() {
        when(generator.generate()).thenReturn(
                user("a", "a@gmail.com", "secret1", Role.USER),
                user("a", "other@gmail.com", "secret1", Role.USER),   // username déjà pris
                user("b", "A@gmail.com", "secret1", Role.USER),       // email déjà pris (casse ignorée)
                user("b", "b@gmail.com", "secret2", Role.ADMIN));

        List<User> users = new GenerateUsersService(generator, 100).generate(2);

        assertThat(users).extracting(User::email).containsExactly("a@gmail.com", "b@gmail.com");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -5, 101})
    void rejectsCountOutOfBounds(int count) {
        GenerateUsersService service = new GenerateUsersService(generator, 100);
        assertThatThrownBy(() -> service.generate(count)).isInstanceOf(InvalidRequestException.class);
    }
}
