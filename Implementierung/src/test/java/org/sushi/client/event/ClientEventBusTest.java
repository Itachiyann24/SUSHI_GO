package org.sushi.client.event;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class ClientEventBusTest {

    private ClientEventBus bus;

    @BeforeEach
    void setUp() {
        bus = new ClientEventBus();
    }

    @Test
    void testConstructor() {
        assertNotNull(bus);
    }

    @Test
    void testSubscribeAndPublish() {
        AtomicBoolean received = new AtomicBoolean(false);

        bus.subscribe(String.class, event -> {
            received.set(true);
        });

        bus.publish("test");
        assertTrue(received.get());
    }

    @Test
    void testSubscribeAndUnsubscribe() {
        AtomicBoolean received = new AtomicBoolean(false);

        var handler = new java.util.function.Consumer<String>() {
            @Override
            public void accept(String event) {
                received.set(true);
            }
        };

        bus.subscribe(String.class, handler);
        bus.publish("test");
        assertTrue(received.get());

        received.set(false);
        bus.unsubscribe(String.class, handler);
        bus.publish("test");
        assertFalse(received.get());
    }

    @Test
    void testMultipleSubscribersSameEvent() {
        AtomicInteger counter = new AtomicInteger(0);

        bus.subscribe(String.class, event -> counter.incrementAndGet());
        bus.subscribe(String.class, event -> counter.incrementAndGet());
        bus.subscribe(String.class, event -> counter.incrementAndGet());

        bus.publish("test");
        assertEquals(3, counter.get());
    }

    @Test
    void testDifferentEventTypes() {
        AtomicBoolean stringReceived = new AtomicBoolean(false);
        AtomicBoolean integerReceived = new AtomicBoolean(false);

        bus.subscribe(String.class, event -> stringReceived.set(true));
        bus.subscribe(Integer.class, event -> integerReceived.set(true));

        bus.publish("test");
        assertTrue(stringReceived.get());
        assertFalse(integerReceived.get());

        bus.publish(123);
        assertTrue(integerReceived.get());
    }

    @Test
    void testEventWithCorrectType() {
        AtomicReference<String> capturedEvent = new AtomicReference<>();

        bus.subscribe(String.class, capturedEvent::set);
        bus.publish("hello world");

        assertEquals("hello world", capturedEvent.get());
    }

    @Test
    void testUnsubscribeNonExistentHandler() {
        // Ne devrait pas lancer d'exception
        var handler = new java.util.function.Consumer<String>() {
            @Override
            public void accept(String event) {
            }
        };
        assertDoesNotThrow(() -> bus.unsubscribe(String.class, handler));
    }

    @Test
    void testSubscribeSameHandlerTwice() {
        AtomicInteger counter = new AtomicInteger(0);

        var handler = new java.util.function.Consumer<String>() {
            @Override
            public void accept(String event) {
                counter.incrementAndGet();
            }
        };

        bus.subscribe(String.class, handler);
        bus.subscribe(String.class, handler); // Même handler ajouté deux fois

        bus.publish("test");
        assertEquals(2, counter.get()); // Le handler est appelé deux fois
    }

    @Test
    void testPublishNoSubscribers() {
        // Ne devrait pas lancer d'exception
        assertDoesNotThrow(() -> bus.publish("test"));
    }

    @Test
    void testPublishNullEvent() {
        AtomicBoolean received = new AtomicBoolean(false);

        bus.subscribe(String.class, event -> {
            if (event == null) {
                received.set(true);
            }
        });

        bus.publish(null);
        // Le handler n'est pas appelé car null n'est pas de type String
        assertFalse(received.get());
    }
}