package tn.esprit.climora_planification.exceptions;

public class ActiviteNotFoundException extends RuntimeException {

    public ActiviteNotFoundException(String message) {
        super(message);
    }
}