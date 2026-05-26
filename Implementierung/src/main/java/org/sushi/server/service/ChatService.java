package org.sushi.server.service;

import org.sushi.server.repository.ChatRepository;
import org.sushi.shared.messages.Message;

public class ChatService {
    private final ChatRepository chatRepository;
    public ChatService(ChatRepository chatRepository) {
        this.chatRepository = chatRepository;
    }

    public void sendMessage(Message message){
        chatRepository.setLastMessage(message);
    }

    public Message getLastMessage(){
        return chatRepository.getLastMessage();
    }
}
