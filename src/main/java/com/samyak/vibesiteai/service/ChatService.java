
package com.samyak.vibesiteai.service;

import com.samyak.vibesiteai.dto.request.ChatRequest;
import com.samyak.vibesiteai.exception.AiProviderException;
import com.samyak.vibesiteai.memory.ConversationMemoryService;
import com.samyak.vibesiteai.prompt.VibeSiteSystemPrompt;
import com.samyak.vibesiteai.tools.WebsiteTools; // NEW
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatClient chatClient;
    private final ConversationMemoryService conversationMemoryService;
    private final WebsiteTools websiteTools; // NEW

    public Flux<String> chatStream(ChatRequest request, String conversationId) {

        // Retrieve previous conversation messages
        List<Message> history =
                conversationMemoryService.getConversationHistory(conversationId);

        // Temporarily collect all incoming response chunks
        StringBuilder fullReply = new StringBuilder();

        // Request a streaming response from the AI provider
        Flux<String> aiStream = Flux.defer(() ->
                chatClient.prompt()
                        .system(VibeSiteSystemPrompt.PROMPT)
                        .messages(history)
                        .user(request.getMessage())
                        .tools(websiteTools) // NEW: Give AI access to website tools
                        .stream()
                        .content()
        );

        return aiStream  // remember we are everytime returning string as its flux: below everhting are in return statement

                // Collect chunks while forwarding them to the client
                .doOnNext(fullReply::append)

                //==================================================================================
                // Save the complete conversation after streaming finishes
                //Mono.defer(() -> ...) — "Wait until someone subscribes, then run this code"
                .concatWith(Mono.defer(() -> {  //differ--> used to wait until strim finish so we can save

                    String reply = fullReply.toString();

                    if (reply.isBlank()) {
                        //Mono.error(throwable) — "Fail with this exception"
                        return Mono.error(
                                new AiProviderException(
                                        "AI provider returned an empty response",
                                        null
                                )
                        );
                    }
                    //if we come here that means their is no exception now reply cna be saved (first we save whatever messege we sent , then we saved reply which we collected in sting buffer)
                    // Store messages only after a successful response
                    conversationMemoryService.addMessage(
                            conversationId,
                            new UserMessage(request.getMessage())
                    );

                    conversationMemoryService.addMessage(
                            conversationId,
                            new AssistantMessage(reply)
                    );
                    //Mono.empty() — "Finish cleanly with 0 items"   //After saving the conversation to conversationMemoryService, you don't want to append any extra text chunks onto the user's streamed reply. Returning Mono.<String>empty() tells Reactor: "Memory is saved; close the stream cleanly now."
                    return Mono.<String>empty(); //if their no problem then this
                }))
                //==================================================================================
                // Handle AI provider errors
                .onErrorMap(exception -> {  //.errormap means if any problem occur during striming
                    if (exception instanceof AiProviderException) {
                        return exception;// api provider exception -->AI provider returned an empty response
                    }

                    return new AiProviderException(
                            "Failed to communicate with AI provider",
                            exception
                    );// their i think not necessary to write 2 exception dirctly we can write server side error
                });
    }
}
