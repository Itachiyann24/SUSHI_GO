package org.sushi.server.exeption;

public class NotEnoughPlayerException extends RuntimeException {
    public NotEnoughPlayerException(String message) {
        super(message);
    }
}
