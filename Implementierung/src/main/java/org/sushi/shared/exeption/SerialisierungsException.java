package org.sushi.shared.exeption;

public class SerialisierungsException extends RuntimeException {
    public SerialisierungsException(String message, Exception e) {
        super(message);
    }
}
