package org.sushi.server.service;

import org.sushi.server.repository.ChatRepository;
import org.sushi.shared.messages.Message;

import java.util.List;

public class ChatService {

    private final ChatRepository repo;

    public ChatService(ChatRepository repo) {
        this.repo = repo;
    }

    public void sendMessage(Message msg) {
        repo.addMessage(msg);
    }

    public List<Message> getAllMessages(String roomId) {
        return repo.getAllMessages(roomId);
    }

    public Message getLastMessage(String roomId) {
        return repo.getLastMessage(roomId);
    }
}

