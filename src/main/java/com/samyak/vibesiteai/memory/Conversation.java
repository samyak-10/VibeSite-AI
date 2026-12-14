
package com.samyak.vibesiteai.memory;

import org.springframework.ai.chat.messages.Message;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Conversation {

    private final List<Message> messages =
            Collections.synchronizedList(new ArrayList<>());

    private volatile Instant lastActivity = Instant.now();

    public List<Message> getMessages() {
        return messages;
    }

    public Instant getLastActivity() {
        return lastActivity;
    }

    public void updateLastActivity() {
        this.lastActivity = Instant.now();
    }
}
