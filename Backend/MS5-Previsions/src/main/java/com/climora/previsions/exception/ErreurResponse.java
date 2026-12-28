// ErreurResponse.java
package com.climora.previsions.exception;
import java.time.LocalDateTime;

public record ErreurResponse(int status, String erreur, String message, LocalDateTime timestamp) {
    public static ErreurResponse of(int status, String erreur, String message) {
        return new ErreurResponse(status, erreur, message, LocalDateTime.now());
    }
}
