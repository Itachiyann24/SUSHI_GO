package org.sushi.client.event;

import org.sushi.shared.messages.Message;

public interface ChatListener {
    void onChatMessageReceived(Message msg);
}
