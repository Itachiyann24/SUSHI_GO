package org.sushi.server.repository;

import org.sushi.shared.messages.Message;

public class ChatRepository {
    private Message lastMessage = null;

    public Message getLastMessage(){return lastMessage;}

    public void setLastMessage(Message msg){lastMessage = msg; }
}
