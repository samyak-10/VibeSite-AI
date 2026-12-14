
package com.samyak.vibesiteai.controller;

import com.samyak.vibesiteai.dto.request.ChatRequest;
import com.samyak.vibesiteai.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public ResponseEntity<Flux<ServerSentEvent<String>>> chat(
            @Valid @RequestBody ChatRequest request) {

        // Reuse the existing conversation ID or generate a new one
        String conversationId = request.getConversationId();

        if (conversationId == null || conversationId.isBlank()) {
            conversationId = UUID.randomUUID().toString();
        }

        // Start the AI response stream
        Flux<ServerSentEvent<String>> responseStream =
                chatService.chatStream(request, conversationId)
                        .map(chunk -> ServerSentEvent.builder(chunk).build());// here we are wrapping the chunk in SSE object

        // Return the stream along with the conversation ID
        return ResponseEntity.ok()
                .header("X-Conversation-Id", conversationId)
                .contentType(MediaType.TEXT_EVENT_STREAM)
                .body(responseStream);
    }
}
