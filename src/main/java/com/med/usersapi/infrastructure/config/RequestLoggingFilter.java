package com.med.usersapi.infrastructure.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Journal d'accès : une ligne par requête API (méthode, URL, statut, durée, utilisateur).
 * Attribue un identifiant de requête (MDC "requestId", en-tête X-Request-Id) repris par
 * toutes les lignes de log produites pendant le traitement de la requête.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingFilter extends OncePerRequestFilter {

    public static final String REQUEST_ID_HEADER = "X-Request-Id";
    public static final String MDC_REQUEST_ID = "requestId";
    public static final String MDC_USER = "user";
    /** Attribut de requête renseigné par le filtre JWT avec l'email de l'utilisateur authentifié. */
    public static final String AUTHENTICATED_USER_ATTRIBUTE = "usersapi.authenticatedUser";

    private static final Logger log = LoggerFactory.getLogger("ACCESS");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String requestId = resolveRequestId(request.getHeader(REQUEST_ID_HEADER));
        MDC.put(MDC_REQUEST_ID, requestId);
        response.setHeader(REQUEST_ID_HEADER, requestId);
        long start = System.currentTimeMillis();
        try {
            chain.doFilter(request, response);
        } finally {
            Object user = request.getAttribute(AUTHENTICATED_USER_ATTRIBUTE);
            log.info("{} {}{} -> {} ({} ms) utilisateur={} ip={}",
                    request.getMethod(),
                    request.getRequestURI(),
                    request.getQueryString() != null ? "?" + request.getQueryString() : "",
                    response.getStatus(),
                    System.currentTimeMillis() - start,
                    user != null ? user : "anonyme",
                    request.getRemoteAddr());
            MDC.remove(MDC_REQUEST_ID);
            MDC.remove(MDC_USER);
        }
    }

    /** Seules les requêtes de l'API sont tracées (pas Swagger UI, la console H2 ni les ressources statiques). */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    /** Réutilise l'identifiant fourni par l'appelant s'il est sûr, sinon en génère un. */
    private static String resolveRequestId(String header) {
        if (header != null && header.matches("[A-Za-z0-9-]{1,64}")) {
            return header;
        }
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
