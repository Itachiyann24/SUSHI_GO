package org.sushi.client.event;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

class ClientEventBusTest {

    @Test
    void testSubscribeAndPublish() {
        ClientEventBus bus = new ClientEventBus();

        AtomicBoolean called = new AtomicBoolean(false);

        Consumer<ChatMessageReceivedEvent> handler = e -> called.set(true);

        bus.subscribe(ChatMessageReceivedEvent.class, handler);

        ChatMessageReceivedEvent event =
                new ChatMessageReceivedEvent("Michel", "Salut", "2026-07-13T17:30:00", "Raum1");

        bus.publish(event);

        assertTrue(called.get());
    }

    @Test
    void testMultipleHandlers() {
        ClientEventBus bus = new ClientEventBus();

        AtomicInteger counter = new AtomicInteger(0);

        Consumer<ChatMessageReceivedEvent> h1 = e -> counter.incrementAndGet();
        Consumer<ChatMessageReceivedEvent> h2 = e -> counter.incrementAndGet();

        bus.subscribe(ChatMessageReceivedEvent.class, h1);
        bus.subscribe(ChatMessageReceivedEvent.class, h2);

        bus.publish(new ChatMessageReceivedEvent("A", "B", "C", "D"));

        assertEquals(2, counter.get());
    }

    @Test
    void testUnsubscribe() {
        ClientEventBus bus = new ClientEventBus();

        AtomicBoolean called = new AtomicBoolean(false);

        Consumer<ChatMessageReceivedEvent> handler = e -> called.set(true);

        bus.subscribe(ChatMessageReceivedEvent.class, handler);
        bus.unsubscribe(ChatMessageReceivedEvent.class, handler);

        bus.publish(new ChatMessageReceivedEvent("A", "B", "C", "D"));

        assertFalse(called.get());
    }

    @Test
    void testPublishWithoutListenersDoesNotCrash() {
        ClientEventBus bus = new ClientEventBus();

        // Aucun listener enregistré → ne doit pas planter
        bus.publish(new ChatMessageReceivedEvent("A", "B", "C", "D"));
    }
}
