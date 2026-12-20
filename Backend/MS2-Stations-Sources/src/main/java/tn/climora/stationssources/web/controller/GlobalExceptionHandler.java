package tn.climora.stationssources.web.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tn.climora.stationssources.exception.BusinessRuleException;
import tn.climora.stationssources.exception.ResourceNotFoundException;
import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;

import java.time.LocalDateTime;
import java.util.Map;

// traduit les exceptions en reponses json avec le bon code http
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, Object> notFound(ResourceNotFoundException e) {
        return corps(404, e.getMessage());
    }

    @ExceptionHandler(BusinessRuleException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Object> conflict(BusinessRuleException e) {
        return corps(409, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> validation(MethodArgumentNotValidException e) {
        String details = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " : " + f.getDefaultMessage())
                .reduce((a, b) -> a + ", " + b)
                .orElse("donnees invalides");
        return corps(400, details);
    }

    @ExceptionHandler({IllegalArgumentException.class, HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> badRequest(Exception e) {
        return corps(400, "requete invalide : " + e.getMessage());
    }

    // erreurs des appels feign vers les autres microservices
    @ExceptionHandler(FeignException.NotFound.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, Object> feignNotFound(FeignException.NotFound e) {
        System.out.println("Appel feign en echec : " + e.getMessage());
        return corps(404, "Ville introuvable");
    }

    @ExceptionHandler(DecodeException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public Map<String, Object> badGateway(DecodeException e) {
        System.out.println("Appel feign en echec : " + e.getMessage());
        return corps(502, "Le service des villes ne fonctionne pas correctement pour le moment");
    }

    @ExceptionHandler({RetryableException.class, FeignException.class})
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Map<String, Object> serviceUnavailable(FeignException e) {
        System.out.println("Appel feign en echec : " + e.getMessage());
        return corps(503, "Le service des villes est indisponible pour le moment");
    }

    private Map<String, Object> corps(int statut, String message) {
        return Map.of("statut", statut, "message", message, "horodatage", LocalDateTime.now().toString());
    }
}
