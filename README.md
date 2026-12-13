# Customer Support AI Agent (Java 22 & LangChain4j)

An interactive console-based Customer Support AI Agent built with **Java 22**, **Maven**, **LangChain4j**, and **Google Gemini (`gemini-3.5-flash-lite`)**. It supports tool calling for order management and store policies, multi-turn chat memory, and environment variable configuration for API key security.

## Key Features
- **Tool Calling (`@Tool`):** Supports `getOrderStatus`, `cancelOrder`, `getRefundStatus`, `updateShippingAddress`, and `fetchPolicyDetails` in `OrderTools`.
- **Business Logic:** Validates order state before updating shipping addresses or cancelling orders (for example, blocking changes once an order is already shipped or cancelled).
- **Chat Memory:** Uses `MessageWindowChatMemory` to retain recent conversation context in the session.
- **Interactive CLI:** Uses `Scanner` for live console chat until `exit` is typed.
- **Secure API Key Handling:** Reads `GEMINI_API_KEY` from environment variables.

## Tech Stack
- Java 22
- Maven
- LangChain4j (`0.36.2`)
- Google Gemini (`gemini-3.5-flash-lite`)

## How to Run
1. Set the `GEMINI_API_KEY` environment variable.
2. Run `CustomerSupportAgent.java` from your IDE or run:
   ```bash
   mvn clean compile
