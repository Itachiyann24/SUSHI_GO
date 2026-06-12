package org.sushi.server.repository;

import org.sushi.shared.messages.Message;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatRepository {

    // roomId -> liste de messages
    private final Map<Integer, List<Message>> messagesByRoom = new HashMap<>();

    public synchronized void addMessage(Message msg) {
        messagesByRoom
                .computeIfAbsent(msg.getRoomId(), id -> new ArrayList<>())
                .add(msg);
    }

    public synchronized List<Message> getAllMessages(int roomId) {
        return new ArrayList<>(messagesByRoom.getOrDefault(roomId, List.of()));
    }

    public synchronized Message getLastMessage(int roomId) {
        List<Message> list = messagesByRoom.get(roomId);
        if (list == null || list.isEmpty()) return null;
        return list.getLast();
    }
}

