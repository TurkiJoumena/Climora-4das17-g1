package tn.esprit.climora_planification.exceptions;

public class ActiviteAlreadyCancelledException extends RuntimeException {

    public ActiviteAlreadyCancelledException(String message) {
        super(message);
    }
}
