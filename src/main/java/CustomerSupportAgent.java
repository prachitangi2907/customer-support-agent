import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;

public class CustomerSupportAgent {

    static class Order {
        String orderId;
        String status;
        String shippingAddress;
        String refundStatus;

        Order(String orderId, String status, String shippingAddress, String refundStatus) {
            this.orderId = orderId;
            this.status = status;
            this.shippingAddress = shippingAddress;
            this.refundStatus = refundStatus;
        }
    }

    static class OrderTools {
        private final Map<String, Order> orders = new HashMap<>();

        OrderTools() {
            orders.put("ORD-123", new Order(
                    "ORD-123",
                    "Shipped via Express - Arriving Tomorrow",
                    "101 FC Road, Pune",
                    "No refund initiated because the order has already shipped."
            ));
            orders.put("ORD-456", new Order(
                    "ORD-456",
                    "Order is being packed - Dispatching soon",
                    "25 Koregaon Park, Pune",
                    "No refund initiated yet."
            ));
        }

        private Order findOrder(String orderId) {
            if (orderId == null) {
                return null;
            }
            return orders.get(orderId.trim().toUpperCase());
        }

        @Tool("Get the shipping status and current shipping address of an order using its order ID")
        public String getOrderStatus(String orderId) {
            Order order = findOrder(orderId);
            if (order == null) {
                return "Order not found";
            }
            return order.status + " (Current shipping address: " + order.shippingAddress + ")";
        }

        @Tool("Cancel an existing order using its order ID")
        public String cancelOrder(String orderId) {
            Order order = findOrder(orderId);
            if (order == null) {
                return "Cannot cancel: Order ID not found.";
            }
            if (order.status.toLowerCase().contains("shipped")) {
                return "Order " + order.orderId + " has already shipped, so it cannot be cancelled.";
            }
            if (order.status.equalsIgnoreCase("Cancelled")) {
                return "Order " + order.orderId + " is already cancelled.";
            }
            order.status = "Cancelled";
            order.refundStatus = "Refund for " + order.orderId + " is initiated and typically reflects within 3-5 business days.";
            return "Order " + order.orderId + " has been successfully cancelled.";
        }

        @Tool("Get the refund status of an order using its order ID")
        public String getRefundStatus(String orderId) {
            Order order = findOrder(orderId);
            if (order == null) {
                return "Refund record not found for the given order ID.";
            }
            return order.refundStatus;
        }

        @Tool("Update the shipping address for an order that has not shipped yet")
        public String updateShippingAddress(String orderId, String newAddress) {
            Order order = findOrder(orderId);
            if (order == null) {
                return "Cannot update address: Order ID not found.";
            }
            if (order.status.toLowerCase().contains("shipped")) {
                return "Cannot update address: Order " + order.orderId + " has already shipped.";
            }
            if (order.status.equalsIgnoreCase("Cancelled")) {
                return "Cannot update address: Order " + order.orderId + " is already cancelled.";
            }
            order.shippingAddress = newAddress;
            return "Shipping address for order " + order.orderId + " has been updated to: " + newAddress;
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
                .chatMemory(MessageWindowChatMemory.withMaxMessages(20))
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

            try {
                String reply = assistant.chat(userInput);
                System.out.println("AI Agent: " + reply);
            } catch (Exception e) {
                System.out.println("Error while processing request: " + e.getMessage());
            }
        }

        scanner.close();
    }
}
