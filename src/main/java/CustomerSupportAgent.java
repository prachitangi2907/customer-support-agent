import java.util.Scanner;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.service.AiServices;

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
    }

    interface Assistant {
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
