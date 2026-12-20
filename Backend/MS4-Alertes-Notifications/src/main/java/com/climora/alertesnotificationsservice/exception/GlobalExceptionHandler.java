package com.climora.alertesnotificationsservice.exception;

import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> introuvable(ResourceNotFoundException e) {
        return reponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ConflitException.class)
    public ResponseEntity<Map<String, Object>> conflit(ConflitException e) {
        return reponse(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> requeteInvalide(IllegalArgumentException e) {
        return reponse(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // MS1 répond 404 : la ville n'existe pas
    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<Map<String, Object>> villeIntrouvable(FeignException.NotFound e) {
        return reponse(HttpStatus.NOT_FOUND, "Ville introuvable dans MS1-Localisation");
    }

    // MS1 arrêté, injoignable ou absent d'Eureka
    @ExceptionHandler({RetryableException.class, FeignException.ServiceUnavailable.class})
    public ResponseEntity<Map<String, Object>> serviceIndisponible(FeignException e) {
        return reponse(HttpStatus.SERVICE_UNAVAILABLE,
                "Le service MS1-Localisation est indisponible");
    }

    // Réponse de MS1 illisible
    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<Map<String, Object>> reponseIllisible(DecodeException e) {
        return reponse(HttpStatus.BAD_GATEWAY,
                "Réponse invalide reçue de MS1-Localisation");
    }

    // Toute autre erreur venant de MS1
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, Object>> erreurDistante(FeignException e) {
        return reponse(HttpStatus.BAD_GATEWAY, "Erreur de MS1-Localisation : " + e.status());
    }

    private ResponseEntity<Map<String, Object>> reponse(HttpStatus status, String message) {
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("timestamp", LocalDateTime.now().toString());
        corps.put("status", status.value());
        corps.put("error", status.getReasonPhrase());
        corps.put("message", message);
        return ResponseEntity.status(status).body(corps);
    }
}
