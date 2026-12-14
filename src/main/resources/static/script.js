
const chatForm = document.getElementById("chat-form");
const messageInput = document.getElementById("message-input");
const chatMessages = document.getElementById("chat-messages");
const sendButton = document.getElementById("send-button");
const newChatButton = document.getElementById("new-chat-button");
const typingIndicator = document.getElementById("typing-indicator");

let conversationId = null;

// Display a message in the chat
function addMessage(message, sender) {
    const messageElement = document.createElement("div");
    messageElement.className = `message ${sender}-message`;

    const bubble = document.createElement("div");
    bubble.className = "message-bubble";
    bubble.textContent = message;

    messageElement.appendChild(bubble);
    chatMessages.appendChild(messageElement);

    chatMessages.scrollTop = chatMessages.scrollHeight;

    return bubble;
}

// Send message to Spring Boot and receive the AI response
async function sendMessage(message) {
    sendButton.disabled = true;
    messageInput.disabled = true;

    if (typingIndicator) {
        typingIndicator.style.display = "block";
    }

    const assistantBubble = addMessage("", "assistant");

    try {
        const response = await fetch("/api/chat", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                conversationId: conversationId,
                message: message
            })
        });

        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || "Failed to get AI response.");
        }

        conversationId = response.headers.get("X-Conversation-Id")
            || conversationId;

        if (!response.body) {
            throw new Error("No response stream received from server.");
        }

        const reader = response.body.getReader();
        const decoder = new TextDecoder("utf-8");

        let buffer = "";

        while (true) {
            const { value, done } = await reader.read();

            buffer += decoder.decode(value || new Uint8Array(), {
                stream: !done
            });

            const events = buffer.split(/\r?\n\r?\n/);
            buffer = events.pop() || "";

            for (const event of events) {
                const lines = event.split(/\r?\n/);

                let eventType = "message";
                let data = "";

                for (const line of lines) {
                    if (line.startsWith("event:")) {
                        eventType = line.substring(6).trim();
                    } else if (line.startsWith("data:")) {
                        data += line.substring(5).trimStart();
                    }
                }

                if (eventType === "error") {
                    throw new Error(data || "AI response failed.");
                }

                if (data && eventType !== "error") {
                    assistantBubble.textContent += data;
                    chatMessages.scrollTop = chatMessages.scrollHeight;
                }
            }

            if (done) break;
        }

        if (!assistantBubble.textContent.trim()) {
            throw new Error("The AI returned an empty response.");
        }

    } catch (error) {
        console.error("Chat error:", error);
        assistantBubble.textContent =
            "Sorry, something went wrong: " + error.message;
    } finally {
        sendButton.disabled = false;
        messageInput.disabled = false;

        if (typingIndicator) {
            typingIndicator.style.display = "none";
        }

        messageInput.focus();
    }
}

// Handle Generate button and form submission
chatForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const message = messageInput.value.trim();

    if (!message) return;

    addMessage(message, "user");

    messageInput.value = "";

    await sendMessage(message);
});

// Start a new conversation
newChatButton.addEventListener("click", function () {
    conversationId = null;
    chatMessages.innerHTML = "";

    addMessage(
        "Hi! I'm VibeSite AI. Describe the website you want to build, and I'll help you create it.",
        "assistant"
    );

    messageInput.value = "";
    messageInput.disabled = false;
    sendButton.disabled = false;
    messageInput.focus();
});

// Suggested website prompts
document.querySelectorAll(".suggestion-card").forEach(card => {
    card.addEventListener("click", function () {
        messageInput.value = this.dataset.prompt;
        messageInput.focus();
    });
});
