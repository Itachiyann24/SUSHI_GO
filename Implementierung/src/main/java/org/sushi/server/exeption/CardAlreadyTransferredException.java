package org.sushi.server.exeption;

public class CardAlreadyTransferredException extends RuntimeException {
    public CardAlreadyTransferredException(String message) {
        super(message);
    }
}
