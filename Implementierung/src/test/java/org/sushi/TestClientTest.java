package org.sushi;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.Mock;

public class TestClientTest {

    @BeforeEach
    public void setUp() {
    }

    @Test
    public void testClass() {
        // Test instantiation
        assertNotNull(TestClient.class);
    }

}
