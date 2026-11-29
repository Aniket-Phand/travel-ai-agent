package com.substring.agent.backend.tools;

import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import com.substring.agent.backend.model.Hotel;

@Component
public class HotelTools {

    private final List<Hotel> hotels = new ArrayList<>(List.of(
        new Hotel("HTL-101", "Taj Mahal Palace", "Mumbai", 4.9, 14500.0, 6, List.of("Pool", "Spa", "Sea View", "Free Breakfast")),
        new Hotel("HTL-102", "Radisson Blu", "Pune", 4.5, 6800.0, 10, List.of("WiFi", "Gym", "Pool", "Airport Shuttle")),
        new Hotel("HTL-103", "The Leela Palace", "Delhi", 4.8, 12000.0, 4, List.of("Spa", "Fine Dining", "WiFi", "Pool")),
        new Hotel("HTL-104", "Novotel Goa Resort", "Goa", 4.4, 5500.0, 14, List.of("Beach Access", "Pool", "Free Breakfast", "WiFi")),
        new Hotel("HTL-105", "ITC Gardenia", "Bengaluru", 4.7, 9200.0, 8, List.of("WiFi", "Pool", "Gym", "Rooftop Lounge")),
        new Hotel("HTL-106", "Rambagh Palace", "Jaipur", 4.9, 16000.0, 3, List.of("Heritage Tour", "Spa", "Pool", "Fine Dining"))
    ));

    @Tool(description = "Search available hotels in a specific city")
    public List<Hotel> searchHotelsByCity(
        @ToolParam(description = "City name, e.g., Mumbai, Pune, Delhi, Goa, Bengaluru, Jaipur") String city
    ) {
        System.out.println("Calling searchHotelsByCity Tool: " + city);
        return hotels.stream()
            .filter(h -> h.city().equalsIgnoreCase(city.trim()))
            .toList();
    }

    @Tool(description = "Search hotels in a city within a maximum budget per night in INR")
    public List<Hotel> searchHotelsUnderBudget(
        @ToolParam(description = "City name") String city,
        @ToolParam(description = "Maximum price per night in INR") double maxPriceInInr
    ) {
        System.out.println("Calling searchHotelsUnderBudget Tool: " + city + " <= " + maxPriceInInr);
        return hotels.stream()
            .filter(h -> h.city().equalsIgnoreCase(city.trim()) && h.pricePerNightInInr() <= maxPriceInInr)
            .toList();
    }

    @Tool(description = "Book rooms at a hotel using its hotel ID for a given number of nights")
    public String bookHotel(
        @ToolParam(description = "Hotel ID, e.g., HTL-101, HTL-104") String hotelId,
        @ToolParam(description = "Number of rooms to book") int rooms,
        @ToolParam(description = "Number of nights to stay") int nights
    ) {
        System.out.println("Calling bookHotel Tool: " + hotelId + " (" + rooms + " rooms, " + nights + " nights)");
        if (rooms <= 0 || nights <= 0) {
            return "Rooms and nights must both be at least 1.";
        }

        for (int i = 0; i < hotels.size(); i++) {
            Hotel h = hotels.get(i);
            if (h.hotelId().equalsIgnoreCase(hotelId.trim())) {
                if (h.availableRooms() < rooms) {
                    return "Only " + h.availableRooms() + " room(s) left at " + h.name() + ".";
                }
                Hotel updated = new Hotel(
                    h.hotelId(), h.name(), h.city(), h.rating(),
                    h.pricePerNightInInr(), h.availableRooms() - rooms, h.amenities()
                );
                hotels.set(i, updated);
                double totalCost = rooms * nights * h.pricePerNightInInr();
                return "Hotel booked! " + rooms + " room(s) for " + nights + " night(s) at " + h.name()
                    + " (" + h.city() + "). Total cost: INR " + totalCost
                    + ". Remaining rooms: " + updated.availableRooms();
            }
        }
        return "Hotel ID " + hotelId + " not found.";
    }
}
