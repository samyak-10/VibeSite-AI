# VibeSite AI

**VibeSite AI** is an AI-powered website builder agent that transforms natural language instructions into functional website projects.

Built using **Java, Spring Boot, Spring AI, and OpenRouter**, VibeSite AI combines large language model capabilities with backend tool execution to automate website development tasks.

Users can describe their website requirements through a conversational interface. The AI agent understands the request, plans the website structure, and uses dedicated file-operation tools to create and manage website files.

Each generated website is organized into its own project directory containing separate HTML, CSS, and JavaScript files.

### Why VibeSite AI?

Traditional website development requires manually creating project directories, writing frontend code, organizing files, and repeatedly modifying code to achieve the desired result.

VibeSite AI aims to simplify this process by allowing users to describe what they want in natural language while an AI agent handles the file-generation workflow.

### Project Objectives

- Build an AI agent capable of understanding website requirements.
- Integrate large language models with Spring Boot using Spring AI.
- Implement AI tool calling for controlled filesystem operations.
- Generate structured website projects using HTML5, CSS3, and vanilla JavaScript.
- Maintain conversational context for follow-up modifications.
- Verify generated files through file-reading and directory-listing tools.

## 2. System Architecture

VibeSite AI follows a tool-calling agent architecture built around Spring Boot and Spring AI.

The frontend communicates with the backend through a REST API. The backend uses Spring AI's ChatClient to interact with an LLM hosted through OpenRouter.

Based on the user's instructions, the AI can request the execution of specific tools. These tools perform controlled file operations through the workspace service, keeping generated website projects organized inside a dedicated workspace.

The application also maintains conversation history and streams AI responses to the frontend using Server-Sent Events (SSE).

### Architecture Diagram

![VibeSite AI System Architecture](doc/images/vibesite-architecture.png)

### Main Components

| Component | Responsibility |
|---|---|
| Frontend | Provides the conversational interface using HTML, CSS and JavaScript. |
| ChatController | Handles chat requests and streams responses to the frontend. |
| ChatService | Coordinates AI interactions, conversation history and tool availability. |
| ConversationMemoryService | Maintains conversation history. |
| Spring AI ChatClient | Manages communication with the configured AI model and tool calling. |
| OpenRouter | Provides access to the hosted large language model. |
| WebsiteTools | Exposes file-operation tools to the AI agent. |
| WorkspaceService | Validates file paths and restricts operations to the configured workspace. |
| VibeSite Workspace | Stores generated website project directories and files. |


## 3. Features and Capabilities

VibeSite AI provides the following capabilities:

### 3.1 Natural Language Website Generation
- Accepts website requirements through a conversational chat interface.
- Understands website structure, content and design requirements.
- Generates website code based on user instructions.

### 3.2 AI-Powered Tool Calling
- Uses Spring AI tool calling to connect LLM reasoning with backend file operations.
- Allows the AI agent to select and invoke available tools based on the task.
- Keeps filesystem operations within the application's controlled workspace.

### 3.3 Automated File Management
- Creates separate directories for website projects.
- Generates HTML, CSS and JavaScript files.
- Reads existing files to inspect generated content.
- Lists project files to verify the generated structure.

### 3.4 Conversation Memory
- Maintains conversation history during an active conversation.
- Supports follow-up instructions using previously exchanged messages.
- Uses in-memory storage to manage conversation context.

### 3.5 Real-Time Response Streaming
- Uses Server-Sent Events (SSE) to stream AI responses to the frontend.
- Displays generated responses progressively instead of waiting for the entire response.

### 3.6 Responsive Chat Interface
- Provides a simple conversational interface for interacting with the AI agent.
- Supports submitting website requirements and viewing AI responses.
- Includes suggested prompts to help users get started.

## 4. Technology Stack

VibeSite AI is built using the following technologies:

| Technology | Purpose |
|---|---|
| **Java** | Core programming language for backend development. |
| **Spring Boot** | Provides the application framework and REST API infrastructure. |
| **Spring AI** | Integrates the language model with the application and enables AI tool calling. |
| **OpenRouter** | Provides API access to the configured large language model. |
| **Maven** | Manages project dependencies and builds the application. |
| **HTML5** | Structures the frontend chat interface and generated websites. |
| **CSS3** | Handles styling and responsive layouts. |
| **JavaScript** | Adds interactivity and manages frontend communication with the backend. |
| **Server-Sent Events (SSE)** | Streams AI responses from the backend to the frontend. |
| **JUnit 5 / Spring Boot Test** | Supports application testing. |

### AI Model

VibeSite AI currently uses the following model through OpenRouter:

`nvidia/nemotron-3.5-lightning:free`

The model can be changed through the application configuration.

## 5. How It Works

VibeSite AI follows an AI-powered workflow to convert natural language instructions into website projects.

### Workflow

1. **User Input:** The user enters website requirements through the frontend chat interface.

2. **Backend Processing:** The frontend sends the request to the Spring Boot backend through the chat REST API.

3. **Conversation Context:** The application retrieves the conversation history to understand the current request and any previous instructions.

4. **AI Processing:** Spring AI's ChatClient sends the user's request and conversation context to the configured language model through OpenRouter.

5. **Tool Selection:** Based on the requirements, the AI model can request the execution of available file-operation tools.

6. **File Operations:** The backend executes the requested tools to create project directories, generate files, read existing content, and list project files.

7. **File Verification:** The AI agent can inspect the generated files and make further changes when required.

8. **Response Streaming:** The backend streams the AI response to the frontend using Server-Sent Events (SSE).

9. **Follow-up Modifications:** Users can provide additional instructions to modify the existing website while maintaining conversation context.

### Generated Website Structure

Each website project is stored in a separate directory inside the configured VibeSite workspace.

Example:

```text
vibesite-workspace/
└── portfolio-website/
    ├── index.html
    ├── style.css
    └── script.js
```

The generated files have separate responsibilities:

- **index.html:** Defines the structure and content of the website.
- **style.css:** Controls the visual appearance and layout.
- **script.js:** Adds interactive functionality.

## 6. Available AI Tools

VibeSite AI uses Spring AI's tool-calling functionality to allow the language model to interact with the application's filesystem through predefined backend methods.

The application currently provides four tools through the `WebsiteTools` component.

### 6.1 createDirectory

Creates a new directory inside the configured VibeSite workspace.

- **Purpose:** Creates a separate directory for each website project.
- **Input:** Relative directory path.
- **Example:** `portfolio-website`

### 6.2 writeFile

Creates a new file or overwrites an existing file with the provided content.

- **Purpose:** Generates HTML, CSS, and JavaScript files.
- **Input:** Relative file path and file content.
- **Example:** `portfolio-website/index.html`

### 6.3 readFile

Reads the contents of an existing file inside the workspace.

- **Purpose:** Allows the AI agent to inspect generated files and understand existing code before making modifications.
- **Input:** Relative file path.
- **Example:** `portfolio-website/style.css`

### 6.4 listFiles

Lists the files and directories inside a website project.

- **Purpose:** Helps verify the generated project structure and identify existing files.
- **Input:** Relative directory path.
- **Example:** `portfolio-website`

### Tool Execution and Workspace Protection

All four tools use the `WorkspaceService` to resolve and validate file paths before performing filesystem operations.

The workspace service includes protections against:

- Absolute file paths.
- Path traversal attempts outside the configured workspace.
- Symbolic links.

This helps restrict file operations to the application's designated workspace.

## 7. Project Structure

The project follows a layered Spring Boot structure, separating controllers, services, configuration, AI tools, and workspace management.

```text
vibesite-ai/
│
├── src/
│   ├── main/
│   │   ├── java/com/samyak/vibesiteai/
│   │   │   │
│   │   │   ├── config/
│   │   │   │   └── AIConfig.java
│   │   │   │
│   │   │   ├── controller/
│   │   │   │   ├── ChatController.java
│   │   │   │   └── HealthController.java
│   │   │   │
│   │   │   ├── dto/
│   │   │   │   └── ChatRequest.java
│   │   │   │
│   │   │   ├── exception/
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   │
│   │   │   ├── memory/
│   │   │   │   └── ConversationMemoryService.java
│   │   │   │
│   │   │   ├── service/
│   │   │   │   └── ChatService.java
│   │   │   │
│   │   │   ├── tools/
│   │   │   │   └── WebsiteTools.java
│   │   │   │
│   │   │   ├── workspace/
│   │   │   │   └── WorkspaceService.java
│   │   │   │
│   │   │   ├── prompt/
│   │   │   │   └── VibeSiteSystemPrompt.java
│   │   │   │
│   │   │   └── VibeSiteAiApplication.java
│   │   │
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── index.html
│   │       │   ├── style.css
│   │       │   └── script.js
│   │       │
│   │       └── application.properties
│   │
│   └── test/
│       └── java/com/samyak/vibesiteai/
│           └── VibeSiteAiApplicationTests.java
│
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

### Package Responsibilities

| Package | Responsibility |
|---|---|
| `config` | Configures Spring AI components. |
| `controller` | Handles incoming HTTP requests. |
| `dto` | Contains request and response data objects. |
| `exception` | Handles application exceptions globally. |
| `memory` | Manages conversation history. |
| `service` | Contains chat and AI interaction logic. |
| `tools` | Provides filesystem tools to the AI agent. |
| `workspace` | Manages workspace paths and filesystem boundaries. |
| `prompt` | Defines the AI agent's system instructions. |

**Note:** The `vibesite-workspace/` directory is generated at runtime and excluded from Git using `.gitignore`.


## 8. Getting Started

Follow these steps to set up and run VibeSite AI on your local machine.

### Prerequisites

Make sure the following are installed:

- **Java 25 or compatible version** supported by the project configuration.
- **Git** for cloning the repository.
- **OpenRouter API Key** for accessing the configured language model.

### 8.1 Clone the Repository

Open a terminal and run:

```bash
git clone https://github.com/samyak-10/VibeSite-AI.git
```

Navigate to the project directory:

```bash
cd VibeSite-AI
```

### 8.2 Configure the API Key

Set your OpenRouter API key as an environment variable.

**Windows PowerShell:**

```powershell
$env:OPENROUTER_API_KEY="your_api_key_here"
```

**Linux / macOS:**

```bash
export OPENROUTER_API_KEY="your_api_key_here"
```

Replace `your_api_key_here` with your actual OpenRouter API key.

### 8.3 Run the Application

**Windows:**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**

```bash
./mvnw spring-boot:run
```

The application starts on:

```text
http://localhost:8080
```

### 8.4 Open VibeSite AI

Open your browser and visit:

[http://localhost:8080](http://localhost:8080)

You can now enter website requirements through the chat interface and let VibeSite AI generate your website files.

### 8.5 Generated Website Files

Generated website projects are stored in the configured workspace directory:

```text
vibesite-workspace/
```

Each website is stored in its own project folder. Open the generated `index.html` file in a browser to view the website.


## 9. Configuration

VibeSite AI uses Spring Boot's `application.properties` file for application configuration.

### 9.1 Application Properties

The following properties are used by the application:

| Property | Description |
|---|---|
| `spring.application.name` | Defines the Spring Boot application name. |
| `spring.ai.openai.base-url` | Configures the OpenRouter API endpoint. |
| `spring.ai.openai.api-key` | Reads the OpenRouter API key from an environment variable. |
| `spring.ai.openai.chat.options.model` | Specifies the language model used by the application. |
| `vibesite.workspace.root` | Defines the root directory for generated website projects. |
| `spring.ai.openai.timeout` | Configures the AI API request timeout. |

### 9.2 Environment Variables

The application uses the following environment variables:

| Variable | Purpose |
|---|---|
| `OPENROUTER_API_KEY` | Provides the API key required to access OpenRouter. |
| `VIBESITE_WORKSPACE` | Optionally overrides the default workspace directory. |

### 9.3 Default Workspace

By default, generated website projects are stored in:

```text
./vibesite-workspace
```

You can change this location by setting the `VIBESITE_WORKSPACE` environment variable.

### 9.4 API Key Security

- Do not hardcode API keys in source code.
- Keep API keys out of Git commits.
- Use environment variables to provide sensitive configuration.
- Never publish your actual API key in the README or repository.

## 10. API Documentation

VibeSite AI exposes REST endpoints for chat interactions and application health checks.

### 10.1 Chat API

Used by the frontend to send website requirements and receive AI-generated responses.

| Property | Value |
|---|---|
| **Endpoint** | `/api/chat` |
| **HTTP Method** | `POST` |
| **Content-Type** | `application/json` |
| **Response Type** | Server-Sent Events (SSE) |

**Request Body:**

```json
{
  "conversationId": "optional-conversation-id",
  "message": "Create a simple personal portfolio website"
}
```

**Request Headers:**

```http
Content-Type: application/json
Accept: text/event-stream
X-Conversation-Id: optional-conversation-id
```

The conversation ID allows the application to maintain context across follow-up requests.

**Example cURL Request:**

```bash
curl -N -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -H "Accept: text/event-stream" \
  -H "X-Conversation-Id: my-conversation" \
  -d "{\"conversationId\":\"my-conversation\",\"message\":\"Create a portfolio website\"}"
```

The backend streams the AI response to the client using Server-Sent Events.

### 10.2 Health Check API

Used to check whether the application is running.

| Property | Value |
|---|---|
| **Endpoint** | `/api/health` |
| **HTTP Method** | `GET` |
| **Purpose** | Checks application availability. |

**Example Request:**

```http
GET http://localhost:8080/api/health
```

### API Notes

- Chat requests require a non-empty message.
- The maximum message length is 2,000 characters.
- AI responses are streamed rather than returned as a single JSON response.
- Conversation history is maintained in application memory.
## 11. Screenshots

### VibeSite AI Chat Interface

The conversational interface allows users to describe website requirements and interact with the AI agent.

![VibeSite AI Chat Interface](doc/images/vibesite-chat.png)

### Generated Website

Example of a website generated by VibeSite AI using natural language instructions.

![Generated Website](doc/images/generated-website1.png)
![Generated Website](doc/images/generated-website2.png)
![Generated Website](doc/images/generated-website3.png)