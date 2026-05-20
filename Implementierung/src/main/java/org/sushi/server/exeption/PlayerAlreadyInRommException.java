package org.sushi.server.exeption;

public class PlayerAlreadyInRommException extends RuntimeException {
    public PlayerAlreadyInRommException(String message) {
        super(message);
    }
}
