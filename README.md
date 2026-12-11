# Customer Support AI Agent (Java 17 & LangChain4j)

An interactive console-based Customer Support AI Agent built with **Java 17**, **Maven**, **LangChain4j**, and **Google Gemini (`gemini-3.5-flash-lite`)**. It supports tool calling for order status and cancellation, multi-turn chat memory, and environment-based API key configuration.

## Key Features
- **Tool Calling (`@Tool`):** Calls `getOrderStatus` and `cancelOrder` from `OrderTools` based on user requests.
- **Business Logic:** Blocks cancellation for already shipped orders (`ORD-123`) and allows cancellation for eligible orders (`ORD-456`).
- **Chat Memory:** Uses `MessageWindowChatMemory` to remember recent messages in the session.
- **Interactive CLI:** Uses `Scanner` for live console chat until `exit` is typed.
- **Secure API Key Handling:** Reads `GEMINI_API_KEY` from environment variables.

## Tech Stack
- Java 17
- Maven
- LangChain4j (`0.36.2`)
- Google Gemini (`gemini-3.5-flash-lite`)

## How to Run
1. Set the `GEMINI_API_KEY` environment variable (in Eclipse: **Run As > Run Configurations... > Environment**).
2. Run `CustomerSupportAgent.java` as a Java Application or run:
   ```bash
   mvn clean compile
