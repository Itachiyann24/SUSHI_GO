package org.sushi.shared.dto;

/**
 * Standard-Erfolgsantwort des Servers.
 * 
 * @author Michel Ange Nji-Le
 */

public record SuccessResponse(
    String message,
    boolean success
) {
    public SuccessResponse(String message) {
        this(message, true);
    }
}