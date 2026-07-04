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

    public List<Message> getAllMessages(String raumName) {
        return repo.getAllMessages(raumName);
    }

    public Message getLastMessage(String raumName) {
        return repo.getLastMessage(raumName);
    }
}

