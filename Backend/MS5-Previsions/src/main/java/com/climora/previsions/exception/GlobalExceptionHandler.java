// GlobalExceptionHandler.java
package com.climora.previsions.exception;

import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErreurResponse> handleNotFound(ResourceNotFoundException e) {
        return reponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<ErreurResponse> handleFeignNotFound(FeignException.NotFound e) {
        log.warn("Ressource distante introuvable : {}", e.getMessage());
        return reponse(HttpStatus.NOT_FOUND, "Ressource introuvable dans un autre microservice (ville ou source)");
    }

    @ExceptionHandler(RetryableException.class)
    public ResponseEntity<ErreurResponse> handleRetryable(RetryableException e) {
        log.warn("Microservice distant injoignable : {}", e.getMessage());
        return reponse(HttpStatus.SERVICE_UNAVAILABLE, "Microservice distant indisponible");
    }

    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<ErreurResponse> handleDecode(DecodeException e) {
        log.error("Réponse distante illisible : {}", e.getMessage());
        return reponse(HttpStatus.BAD_GATEWAY, "Réponse illisible d'un autre microservice");
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ErreurResponse> handleFeign(FeignException e) {
        log.warn("Erreur d'appel distant (HTTP {}) : {}", e.status(), e.getMessage());
        HttpStatus status = (e.status() >= 400 && e.status() < 500)
            ? HttpStatus.BAD_GATEWAY : HttpStatus.SERVICE_UNAVAILABLE;
        return reponse(status, "Erreur lors de l'appel à un autre microservice");
    }

    @ExceptionHandler(ServiceUnavailableException.class)
    public ResponseEntity<ErreurResponse> handleUnavailable(ServiceUnavailableException e) {
        return reponse(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
    }

    @ExceptionHandler(ExternalApiException.class)
    public ResponseEntity<ErreurResponse> handleExternalApi(ExternalApiException e) {
        log.error("API météo externe : {}", e.getMessage());
        return reponse(HttpStatus.BAD_GATEWAY, e.getMessage());
    }

    private ResponseEntity<ErreurResponse> reponse(HttpStatus status, String message) {
        return ResponseEntity.status(status)
            .body(ErreurResponse.of(status.value(), status.getReasonPhrase(), message));
    }
}
