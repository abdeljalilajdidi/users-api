package com.med.usersapi.infrastructure.adapter.out.faker;

import com.med.usersapi.domain.model.Role;
import com.med.usersapi.domain.model.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

class DatafakerUserGeneratorAdapterTest {

    private final List<User> users = IntStream.range(0, 500)
            .mapToObj(i -> new DatafakerUserGeneratorAdapter().generate())
            .toList();

    @Test
    void allFieldsAreFilled() {
        assertThat(users).allSatisfy(u -> {
            assertThat(u.firstName()).isNotBlank();
            assertThat(u.lastName()).isNotBlank();
            assertThat(u.city()).isNotBlank();
            assertThat(u.company()).isNotBlank();
            assertThat(u.jobPosition()).isNotBlank();
            assertThat(u.mobile()).isNotBlank();
            assertThat(u.username()).matches("[a-z]+\\.[a-z]+\\d+");
            assertThat(u.email()).matches("^[^@\\s]+@[^@\\s]+\\.[a-z]+$");
            assertThat(u.avatar()).startsWith("https://");
            assertThat(u.country()).matches("[A-Z]{2}").isIn("FR", "ES", "PT");
            assertThat(u.birthDate()).isBefore(LocalDate.now().minusYears(17));
        });
    }

    @Test
    void passwordHasBetween6And10Characters() {
        assertThat(users).allSatisfy(u -> assertThat(u.password()).hasSizeBetween(6, 10));
    }

    @Test
    void roleIsUserOrAdminAndBothAppear() {
        assertThat(users).extracting(User::role).containsOnly(Role.USER, Role.ADMIN).contains(Role.USER, Role.ADMIN);
    }

    @Test
    void noPlaceholderValues() {
        assertThat(users).allSatisfy(u -> {
            String all = String.join("|", u.firstName(), u.lastName(), u.email(), u.username(), u.company())
                    .toLowerCase(Locale.ROOT);
            assertThat(all).doesNotContain("example", "test", "lorem");
        });
    }
}
