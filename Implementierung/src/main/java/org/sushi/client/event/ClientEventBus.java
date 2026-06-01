package org.sushi.client.event;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class ClientEventBus {
    private final Map<Class<?>, List<Consumer<?>>> listeners = new HashMap<>();

    public <T> void subscribe(Class<T> enventType, Consumer<T> handler){
        //Ist das EventType nicht vorhanden, wird key in die Map hinzugefügt, sein Wert entspricht
        // ein neues Array, darin wir handler hinzufügen
        listeners.computeIfAbsent(enventType, k -> new ArrayList<>()).add(handler);
    }

    public <T> void unsubscribe(Class<T> enventType, Consumer<T> handler){
        listeners.get(enventType).remove(handler);
    }

    public <T> void publish(T event){
        List<Consumer<?>> handlers = listeners.get(event.getClass());
        if(handlers != null){
            for(Consumer<?> handler : handlers){
                ((Consumer<T>)handler).accept(event);
            }
        }
    }


}