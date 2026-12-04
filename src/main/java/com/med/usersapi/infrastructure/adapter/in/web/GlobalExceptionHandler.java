package com.med.usersapi.infrastructure.adapter.in.web;

import com.med.usersapi.domain.exception.InvalidCredentialsException;
import com.med.usersapi.domain.exception.InvalidRequestException;
import com.med.usersapi.domain.exception.ProfileAccessDeniedException;
import com.med.usersapi.domain.exception.UserNotFoundException;
import com.med.usersapi.infrastructure.adapter.in.web.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ErrorResponse> invalidCredentials(InvalidCredentialsException e, HttpServletRequest req) {
        return error(HttpStatus.UNAUTHORIZED, e.getMessage(), req);
    }

    @ExceptionHandler(ProfileAccessDeniedException.class)
    public ResponseEntity<ErrorResponse> accessDenied(ProfileAccessDeniedException e, HttpServletRequest req) {
        return error(HttpStatus.FORBIDDEN, e.getMessage(), req);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> notFound(UserNotFoundException e, HttpServletRequest req) {
        return error(HttpStatus.NOT_FOUND, e.getMessage(), req);
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponse> invalidRequest(InvalidRequestException e, HttpServletRequest req) {
        logClientError(HttpStatus.BAD_REQUEST, e.getMessage(), req);
        return error(HttpStatus.BAD_REQUEST, e.getMessage(), req);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException e, HttpServletRequest req) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " : " + f.getDefaultMessage())
                .reduce((a, b) -> a + ", " + b)
                .orElse("Requête invalide");
        logClientError(HttpStatus.BAD_REQUEST, message, req);
        return error(HttpStatus.BAD_REQUEST, message, req);
    }

    @ExceptionHandler({MissingServletRequestParameterException.class, MissingServletRequestPartException.class,
            MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class,
            MultipartException.class})
    public ResponseEntity<ErrorResponse> badRequest(Exception e, HttpServletRequest req) {
        logClientError(HttpStatus.BAD_REQUEST, e.getMessage(), req);
        if (e instanceof MaxUploadSizeExceededException) {
            return error(HttpStatus.CONTENT_TOO_LARGE, "Fichier trop volumineux", req);
        }
        return error(HttpStatus.BAD_REQUEST, "Requête invalide : " + e.getMessage(), req);
    }

    /** Toute erreur non prévue : trace complète dans les logs, message générique pour le client. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> unexpected(Exception e, HttpServletRequest req) {
        // Exceptions Spring MVC portant leur propre statut (404 ressource inconnue, 405, 415...)
        if (e instanceof org.springframework.web.ErrorResponse springError) {
            HttpStatus status = HttpStatus.valueOf(springError.getStatusCode().value());
            logClientError(status, e.getMessage(), req);
            return error(status, e.getMessage(), req);
        }
        log.error("Erreur inattendue sur {} {}", req.getMethod(), req.getRequestURI(), e);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", req);
    }

    private static void logClientError(HttpStatus status, String message, HttpServletRequest req) {
        log.warn("{} {} -> {} : {}", req.getMethod(), req.getRequestURI(), status.value(), message);
    }

    private static ResponseEntity<ErrorResponse> error(HttpStatus status, String message, HttpServletRequest req) {
        return ResponseEntity.status(status)
                .body(new ErrorResponse(Instant.now(), status.value(), status.getReasonPhrase(), message,
                        req.getRequestURI()));
    }
}
