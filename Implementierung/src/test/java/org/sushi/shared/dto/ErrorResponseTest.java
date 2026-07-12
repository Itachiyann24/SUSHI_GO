package org.sushi.shared.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ErrorResponseTest {
    @Test
    void testConstructorWithMessage() {
        ErrorResponse dto = new ErrorResponse("Error!");
        assertNotNull(dto);
        assertEquals("Error!", dto.message());
        assertFalse(dto.success());
    }

    @Test
    void testConstructorWithMessageAndSuccess() {
        ErrorResponse dto = new ErrorResponse("Error!", false);
        assertFalse(dto.success());
    }
}
