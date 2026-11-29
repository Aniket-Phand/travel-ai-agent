package com.substring.agent.backend.tools;

import java.util.Map;
import java.util.Set;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class InventoryTools {

    private final Map<String, Integer> stock = Map.of(
        "Bluetooth Headphones", 5,
        "Wireless Headphones", 24,
        "USB-C", 0,
        "Smartphone Case", 45,
        "WebCam", 13
    );

    @Tool(description = "Check the stock availability of a product by its name")
    public String checkStock(String productName) {
        System.out.println("Calling checkStock Tool");
        System.out.println("Checking stock for product: " + productName);

        if (productName == null || productName.isBlank()) {
            return "Please provide a product name.";
        }

        return stock.entrySet().stream()
            .filter(entry -> entry.getKey().equalsIgnoreCase(productName.trim()))
            .findFirst()
            .map(entry -> entry.getValue() > 0
                ? "In Stock: " + entry.getValue() + " units available for " + entry.getKey()
                : entry.getKey() + " is currently Out of Stock")
            .orElse("Product not found");
    }

    @Tool(description = "Get the total count of unique product types in the inventory catalog")
    public Integer getTotalProductsInStock() {
        System.out.println("Calling getTotalProductsInStock Tool");
        return stock.size();
    }

    @Tool(description = "List all available product names in the inventory catalog")
    public Set<String> listAllProducts() {
        System.out.println("Calling listAllProducts Tool");
        return stock.keySet();
    }

    
}
