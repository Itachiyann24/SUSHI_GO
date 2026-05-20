package org.sushi.server.exeption;

public class InvalidRoomIdException extends RuntimeException {
    public InvalidRoomIdException(String message) {
        super(message);
    }
}
