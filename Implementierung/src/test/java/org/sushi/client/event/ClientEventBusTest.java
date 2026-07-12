package org.sushi.client.event;

import org.junit.jupiter.api.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;

class ClientEventBusTest {
    @Test
    void testConstructor() {
        ClientEventBus bus = new ClientEventBus();
        assertNotNull(bus);
    }

    @Test
    void testSubscribeAndPublish() {
        ClientEventBus bus = new ClientEventBus();
        AtomicBoolean received = new AtomicBoolean(false);
        
        bus.subscribe(String.class, event -> {
            received.set(true);
        });
        
        bus.publish("test");
        assertTrue(received.get());
    }

    @Test
    void testSubscribeAndUnsubscribe() {
        ClientEventBus bus = new ClientEventBus();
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
    void testChatMessageReceivedEvent() {
        ChatMessageReceivedEvent event = new ChatMessageReceivedEvent("sender", "text", "timestamp", "room");
        assertNotNull(event);
        assertEquals("sender", event.getSender());
        assertEquals("text", event.getText());
        assertEquals("timestamp", event.getTimestamp());
    }

    @Test
    void testGameStartedEvent() {
        GameStartedEvent event = new GameStartedEvent("room", "host");
        assertNotNull(event);
        assertEquals("room", event.getRaumName());
        assertEquals("host", event.getHost());
    }
}
