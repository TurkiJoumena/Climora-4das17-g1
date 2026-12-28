package tn.esprit.climora_planification.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Activité introuvable
    @ExceptionHandler(ActiviteNotFoundException.class)
    public ResponseEntity<String> handleActiviteNotFound(
            ActiviteNotFoundException ex) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ex.getMessage());
    }

    // Type d'activité introuvable
    @ExceptionHandler(TypeActiviteNotFoundException.class)
    public ResponseEntity<String> handleTypeActiviteNotFound(
            TypeActiviteNotFoundException ex) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ex.getMessage());
    }

    // Activité déjà annulée
    @ExceptionHandler(ActiviteAlreadyCancelledException.class)
    public ResponseEntity<String> handleActiviteAlreadyCancelled(
            ActiviteAlreadyCancelledException ex) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }
}
