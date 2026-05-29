package org.sushi.shared.dto;

/**
 * Standard-Erfolgsantwort des Servers.
 * 
 * @author Pascal Nague
 */

public record SuccessResponse(
    String message,
    boolean success
) {
    public SuccessResponse(String message) {
        this(message, true);
    }
}