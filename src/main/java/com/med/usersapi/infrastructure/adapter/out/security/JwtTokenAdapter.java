package com.med.usersapi.infrastructure.adapter.out.security;

import com.med.usersapi.application.port.out.TokenProviderPort;
import com.med.usersapi.domain.model.User;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

/** Adaptateur sortant : génération et validation des JWT (HMAC-SHA256) avec jjwt. */
@Component
public class JwtTokenAdapter implements TokenProviderPort {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenAdapter.class);

    private final SecretKey key;
    private final Duration validity;

    public JwtTokenAdapter(@Value("${app.jwt.secret}") String base64Secret,
                           @Value("${app.jwt.expiration-minutes:60}") long expirationMinutes) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(base64Secret));
        this.validity = Duration.ofMinutes(expirationMinutes);
    }

    @Override
    public String generateToken(User user) {
        Instant now = Instant.now();
        log.debug("Génération d'un JWT pour {} (validité {} min)", user.email(), validity.toMinutes());
        return Jwts.builder()
                .subject(user.email())
                .claim("email", user.email())
                .claim("username", user.username())
                .claim("role", user.role().value())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(validity)))
                .signWith(key)
                .compact();
    }

    @Override
    public Optional<String> extractEmail(String token) {
        try {
            String email = Jwts.parser().verifyWith(key).build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .get("email", String.class);
            return Optional.ofNullable(email);
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("JWT rejeté : {}", e.getMessage());
            return Optional.empty();
        }
    }
}
