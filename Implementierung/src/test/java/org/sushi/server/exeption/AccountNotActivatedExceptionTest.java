package org.sushi.server.exeption;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AccountNotActivatedExceptionTest {

    @Test
    void testDefaultConstructor() {
        AccountNotActivatedException e = new AccountNotActivatedException();
        assertNotNull(e);
    }

    @Test
    void testAccountNotActivatedExceptionIsRuntimeException() {
        AccountNotActivatedException e = new AccountNotActivatedException();
        assertTrue(e instanceof RuntimeException);
    }
}
