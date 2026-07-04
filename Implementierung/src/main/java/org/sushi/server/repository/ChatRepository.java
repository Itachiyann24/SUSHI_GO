package org.sushi.server.repository;

import org.sushi.shared.messages.Message;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatRepository {

    // roomId -> list of message
    private final Map<String, List<Message>> messagesByRoom = new HashMap<>();

    public synchronized void addMessage(Message msg) {
        messagesByRoom
                .computeIfAbsent(msg.getRaumName(), name -> new ArrayList<>())
                .add(msg);
    }

    public synchronized List<Message> getAllMessages(String roomId) {
        return new ArrayList<>(messagesByRoom.getOrDefault(roomId, List.of()));
    }

    public synchronized Message getLastMessage(String roomId) {
        List<Message> list = messagesByRoom.get(roomId);
        if (list == null || list.isEmpty()) return null;
        return list.getLast();
    }



}

