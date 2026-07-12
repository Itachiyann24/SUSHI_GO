package org.sushi.shared.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SuccessResponseTest {
    @Test
    void testConstructorWithMessage() {
        SuccessResponse dto = new SuccessResponse("Success!");
        assertNotNull(dto);
        assertEquals("Success!", dto.message());
        assertTrue(dto.success());
    }

    @Test
    void testConstructorWithMessageAndSuccess() {
        SuccessResponse dto = new SuccessResponse("Success!", true);
        assertTrue(dto.success());
    }

    @Test
    void testConstructorWithFalse() {
        SuccessResponse dto = new SuccessResponse("Failed!", false);
        assertFalse(dto.success());
    }
}
