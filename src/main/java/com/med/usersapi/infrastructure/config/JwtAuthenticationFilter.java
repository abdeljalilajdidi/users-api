package com.med.usersapi.infrastructure.config;

import com.med.usersapi.application.port.out.TokenProviderPort;
import com.med.usersapi.application.port.out.UserRepositoryPort;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Adaptateur entrant : lit le jeton "Authorization: Bearer ...", vérifie sa signature et
 * place l'utilisateur (identifié par son email) dans le contexte de sécurité.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private static final String BEARER = "Bearer ";

    private final TokenProviderPort tokenProvider;
    private final UserRepositoryPort repository;

    public JwtAuthenticationFilter(TokenProviderPort tokenProvider, UserRepositoryPort repository) {
        this.tokenProvider = tokenProvider;
        this.repository = repository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith(BEARER)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            var email = tokenProvider.extractEmail(header.substring(BEARER.length()).trim());
            if (email.isEmpty()) {
                log.warn("Jeton JWT invalide ou expiré sur {} {}", request.getMethod(), request.getRequestURI());
            }
            email.flatMap(repository::findByEmail)
                    .ifPresentOrElse(user -> {
                        var authority = new SimpleGrantedAuthority("ROLE_" + user.role().name());
                        var authentication = new UsernamePasswordAuthenticationToken(
                                user.email(), null, List.of(authority));
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                        request.setAttribute(RequestLoggingFilter.AUTHENTICATED_USER_ATTRIBUTE, user.email());
                        MDC.put(RequestLoggingFilter.MDC_USER, user.username());
                        log.debug("Requête authentifiée : username={}, rôle={}", user.username(), user.role().value());
                    }, () -> email.ifPresent(e ->
                            log.warn("Jeton valide mais utilisateur inconnu en base : {}", e)));
        }
        chain.doFilter(request, response);
    }
}
