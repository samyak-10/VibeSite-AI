
package com.samyak.vibesiteai.memory;

import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ConversationMemoryService {

    private static final int MAX_HISTORY_MESSAGES = 10;

    private final Map<String, Conversation> conversations =
            new ConcurrentHashMap<>();

    public List<Message> getConversationHistory(String conversationId) {

        Conversation conversation = conversations.computeIfAbsent(
                conversationId,
                id -> new Conversation()
        );

        synchronized (conversation) {

            conversation.updateLastActivity(); //setter class in conversation

            List<Message> messages = conversation.getMessages();

            synchronized (messages) {

                int startIndex = Math.max(
                        0,
                        messages.size() - MAX_HISTORY_MESSAGES
                );

                return new ArrayList<>(
                        messages.subList(startIndex, messages.size())
                );
            }
        }
    }

    public void addMessage(String conversationId, Message message) {

        Conversation conversation = conversations.computeIfAbsent(
                conversationId,
                id -> new Conversation()
        );

        synchronized (conversation) {

            List<Message> messages = conversation.getMessages();

            synchronized (messages) {
                messages.add(message);
            }

            conversation.updateLastActivity();
        }
    }

    public int cleanupInactiveConversations(Instant expiryTime) {

        int removedCount = 0;

        for (Map.Entry<String, Conversation> entry : conversations.entrySet()) {

            String conversationId = entry.getKey();
            Conversation conversation = entry.getValue();

            synchronized (conversation) {

                if (conversation.getLastActivity().isBefore(expiryTime)) {

                    if (conversations.remove(conversationId, conversation)) {  //Was the conversation actually deleted
                        removedCount++;
                    }
                }
            }
        }

        return removedCount;
    }
}
