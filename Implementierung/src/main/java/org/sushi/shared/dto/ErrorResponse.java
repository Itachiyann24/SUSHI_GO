package org.sushi.shared.dto;

/**
 * Standard-Fehlerantwort des Servers.
 * 
 * @author Pascal Nague
 * @version 1.0
 */


public record ErrorResponse(
    String message,
    boolean success
) {
    public ErrorResponse(String message) {
        this(message, false);
    }
}