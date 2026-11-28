package com.substring.agent.backend.tools;
import java.util.Map;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;


@Component 
public class OrderTools {


    //dummy data 
    private final Map<String, String> orders = Map.of(
        "1041","Shipped - arriving tomorrow",
        "1051","Processing - not yet shipped",
        "1061","Cancelled - out of stock",
        "1071","Cancelled - arriving next week",
        "1081","Shipped - arriving next week"
    );

    @Tool(description = "Get the status of an customer order by its order Id")
    public String getOrderStatus(String orderId){
        System.out.println("calling getOrderStatus Tool");
        System.out.println("Fetching order status for order ID: "+ orderId);
        return orders.getOrDefault(orderId, "Order not found");
    }

    @Tool(description = "Cancle a customer order by its order ID")
    public String cancleOrder(String orderId){
        System.out.println("Calling cancleOrder tool");
        System.out.println("Attempting to cancle order with ID: "+ orderId);
        if(orders.containsKey(orderId)){
            return "Order " + orderId + " has been cancelled.";
        }
        else{
            return "Order not found";
        }
    }

    //more order tools we can create here...

    @Tool(description = "Get the total count of customer orders")
    public Integer getOrderCount(){
        System.out.println("calling getOrderCount Tool");
        return orders.size();
    }
    
}
