package com.med.usersapi.infrastructure.adapter.out.security;

import com.med.usersapi.domain.model.Role;
import com.med.usersapi.domain.model.User;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static com.med.usersapi.TestUsers.user;
import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenAdapterTest {

    private static final String SECRET = Base64.getEncoder()
            .encodeToString("une-cle-de-test-suffisamment-longue-pour-hs256".getBytes(StandardCharsets.UTF_8));

    private final JwtTokenAdapter adapter = new JwtTokenAdapter(SECRET, 60);
    private final User alice = user("alice", "alice@gmail.com", "h", Role.ADMIN);

    @Test
    void tokenContainsUserEmail() {
        String token = adapter.generateToken(alice);

        assertThat(token.split("\\.")).hasSize(3);
        String payload = new String(Base64.getUrlDecoder().decode(token.split("\\.")[1]), StandardCharsets.UTF_8);
        assertThat(payload).contains("\"email\":\"alice@gmail.com\"").contains("\"sub\":\"alice@gmail.com\"");
        assertThat(adapter.extractEmail(token)).contains("alice@gmail.com");
    }

    @Test
    void rejectsTamperedOrForeignToken() {
        String other = Base64.getEncoder()
                .encodeToString("une-autre-cle-de-test-suffisamment-longue-hs256".getBytes(StandardCharsets.UTF_8));
        String foreign = new JwtTokenAdapter(other, 60).generateToken(alice);

        assertThat(adapter.extractEmail(foreign)).isEmpty();
        assertThat(adapter.extractEmail("not.a.jwt")).isEmpty();
        assertThat(adapter.extractEmail("")).isEmpty();
    }

    @Test
    void rejectsExpiredToken() {
        String expired = new JwtTokenAdapter(SECRET, -1).generateToken(alice);
        assertThat(adapter.extractEmail(expired)).isEmpty();
    }
}
