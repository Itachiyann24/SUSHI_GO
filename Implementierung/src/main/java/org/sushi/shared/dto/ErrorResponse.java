package org.sushi.shared.dto;

/**
 * Standard-Fehlerantwort des Servers.
 * 
 * @author Michel Ange Nji-Le
 */


public record ErrorResponse(
    String message,
    boolean success
) {
    public ErrorResponse(String message) {
        this(message, false);
    }
}