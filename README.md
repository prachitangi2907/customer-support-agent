# Customer Support AI Agent (Java 17 & LangChain4j)

An interactive console-based Customer Support AI Agent built with **Java 17**, **Maven**, **LangChain4j**, and **Google Gemini (`gemini-3.5-flash-lite`)**. It uses `@Tool` function calling, `@P` parameter descriptions, a strict `@SystemMessage` prompt, multi-turn chat memory, and environment variable configuration for API key security.

## Key Features

- **Tool Calling (`@Tool` & `@P`)**: Automatically invokes order management and store policy tools based on natural language queries.
- **Strict Policy & Tool Enforcement**: Uses a `@SystemMessage` instruction so the assistant relies on tools rather than guessing policy or order details.
- **Multi-Turn Chat Memory**: Retains recent conversation context using `MessageWindowChatMemory`.
- **Secure Configuration**: Reads the Gemini API key from the `GEMINI_API_KEY` environment variable instead of hardcoding secrets.

## Available Tools (`OrderTools`)

1. **`getOrderStatus(String orderId)`**: Checks shipping status for sample orders (`ORD-123` is shipped; `ORD-456` is being packed).
2. **`cancelOrder(String orderId)`**: Cancels eligible orders (`ORD-456` can be cancelled; `ORD-123` cannot be cancelled because it has already shipped).
3. **`getRefundStatus(String orderId)`**: Returns refund status for an order ID (`ORD-123` has no refund initiated as it is shipped; `ORD-456` refund is initiated and reflects in 3–5 business days).
4. **`updateShippingAddress(String orderId, String newAddress)`**: Updates the delivery address only if the order has not shipped yet (`ORD-456` succeeds; `ORD-123` is rejected).
5. **`fetchPolicyDetails(String category)`**: Looks up store return, exchange, and refund policy details (30-day return/exchange window in unused condition with original packaging; refunds processed within 3–5 business days after inspection).

## Prerequisites

- **Java 17** or later
- **Maven**
- **Gemini API Key** set in your environment variables:

```bash
export GEMINI_API_KEY="your_api_key_here"
