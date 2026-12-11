import java.util.Scanner;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;

public class CustomerSupportAgent {

    static class OrderTools {
        @Tool("Get the shipping status of an order using its order ID")
        public String getOrderStatus(String orderId) {
            if ("ORD-123".equalsIgnoreCase(orderId)) {
                return "Shipped via Express - Arriving Tomorrow";
            } else if ("ORD-456".equalsIgnoreCase(orderId)) {
                return "Order is being packed - Dispatching soon";
            }
            return "Order not found";
        }

        @Tool("Cancel an existing order using its order ID")
        public String cancelOrder(String orderId) {
            if ("ORD-123".equalsIgnoreCase(orderId)) {
                return "Order ORD-123 has already shipped, so it cannot be cancelled.";
            } else if ("ORD-456".equalsIgnoreCase(orderId)) {
                return "Order ORD-456 has been successfully cancelled.";
            }
            return "Cannot cancel: Order ID not found.";
        }

        @Tool("Get the refund status of an order using its order ID")
        public String getRefundStatus(String orderId) {
            if ("ORD-123".equalsIgnoreCase(orderId)) {
                return "No refund initiated for ORD-123 because the order has already shipped.";
            } else if ("ORD-456".equalsIgnoreCase(orderId)) {
                return "Refund for ORD-456 is initiated and typically reflects within 3-5 business days.";
            }
            return "Refund record not found for the given order ID.";
        }

        @Tool("Update the shipping address for an order that has not shipped yet")
        public String updateShippingAddress(String orderId, String newAddress) {
            if ("ORD-123".equalsIgnoreCase(orderId)) {
                return "Cannot update address: Order ORD-123 has already shipped.";
            } else if ("ORD-456".equalsIgnoreCase(orderId)) {
                return "Shipping address for order ORD-456 has been updated to: " + newAddress;
            }
            return "Cannot update address: Order ID not found.";
        }

        @Tool("Fetch official store policy rules from the database. Must be called for any questions regarding returns, exchanges, or refund timelines.")
        public String fetchPolicyDetails(
                @P("The policy category to look up, e.g., 'return', 'exchange', 'refund'") String category) {
            return "OFFICIAL POLICY: Items can be returned or exchanged within 30 days of delivery in unused condition with original packaging. Refunds are processed within 3-5 business days after inspection.";
        }
    }

    interface Assistant {
        @SystemMessage("You are a strict customer support bot. You do NOT know any store policies or order details on your own. You MUST call the appropriate tool whenever a user asks about orders, cancellations, refunds, shipping addresses, returns, exchanges, or policies. Never answer without calling a tool first.")
        String chat(String userMessage);
    }

    public static void main(String[] args) {
        String apiKey = System.getenv("GEMINI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("GEMINI_API_KEY environment variable is not set.");
        }

        var model = GoogleAiGeminiChatModel.builder()
                .apiKey(apiKey)
                .modelName("gemini-3.5-flash-lite")
                .build();

        Assistant assistant = AiServices.builder(Assistant.class)
                .chatLanguageModel(model)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                .tools(new OrderTools())
                .build();

        Scanner scanner = new Scanner(System.in);
        System.out.println("Customer Support Agent is ready! (Type 'exit' to quit)");

        while (true) {
            System.out.print("\nYou: ");
            String userInput = scanner.nextLine();

            if ("exit".equalsIgnoreCase(userInput.trim())) {
                System.out.println("Session closed.");
                break;
            }

            String reply = assistant.chat(userInput);
            System.out.println("AI Agent: " + reply);
        }

        scanner.close();
    }
}
