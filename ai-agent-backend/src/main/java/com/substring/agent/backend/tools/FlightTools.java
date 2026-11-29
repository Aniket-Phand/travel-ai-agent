package com.substring.agent.backend.tools;

import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import com.substring.agent.backend.model.Flight;

@Component
public class FlightTools {

    private final List<Flight> flights = new ArrayList<>(List.of(
        new Flight("6E-204", "IndiGo", "Pune", "Delhi", "08:30 AM", "10:45 AM", 5400.0, 12),
        new Flight("AI-852", "Air India", "Pune", "Delhi", "06:15 PM", "08:35 PM", 6200.0, 5),
        new Flight("UK-940", "Air India", "Mumbai", "Bengaluru", "09:00 AM", "10:45 AM", 4100.0, 18),
        new Flight("6E-512", "IndiGo", "Pune", "Goa", "11:20 AM", "12:30 PM", 3200.0, 9),
        new Flight("SG-401", "SpiceJet", "Delhi", "Jaipur", "07:10 AM", "08:15 AM", 2800.0, 4),
        new Flight("EK-501", "Emirates", "Mumbai", "Dubai", "04:30 AM", "06:10 AM", 18500.0, 7)
    ));

    @Tool(description = "Search available flights between an origin city and a destination city")
    public List<Flight> searchFlights(
        @ToolParam(description = "Departure city name, e.g., Pune, Mumbai, Delhi") String origin,
        @ToolParam(description = "Arrival city name, e.g., Delhi, Goa, Bengaluru, Dubai") String destination
    ) {
        System.out.println("Calling searchFlights Tool: " + origin + " -> " + destination);
        return flights.stream()
            .filter(f -> f.origin().equalsIgnoreCase(origin.trim())
                      && f.destination().equalsIgnoreCase(destination.trim()))
            .toList();
    }

    @Tool(description = "Get full details of a specific flight by its flight number")
    public String getFlightDetails(
        @ToolParam(description = "Flight number, e.g., 6E-204, AI-852") String flightNumber
    ) {
        System.out.println("Calling getFlightDetails Tool: " + flightNumber);
        return flights.stream()
            .filter(f -> f.flightNumber().equalsIgnoreCase(flightNumber.trim()))
            .findFirst()
            .map(Flight::toString)
            .orElse("Flight " + flightNumber + " not found.");
    }

    @Tool(description = "Book one or more seats on a flight using its flight number")
    public String bookFlight(
        @ToolParam(description = "Flight number to book, e.g., 6E-204") String flightNumber,
        @ToolParam(description = "Number of seats to book") int seats
    ) {
        System.out.println("Calling bookFlight Tool: " + flightNumber + " (" + seats + " seats)");
        if (seats <= 0) {
            return "Seat count must be at least 1.";
        }

        for (int i = 0; i < flights.size(); i++) {
            Flight f = flights.get(i);
            if (f.flightNumber().equalsIgnoreCase(flightNumber.trim())) {
                if (f.availableSeats() < seats) {
                    return "Not enough seats available on " + f.flightNumber() + ". Only " + f.availableSeats() + " left.";
                }
                Flight updated = new Flight(
                    f.flightNumber(), f.airline(), f.origin(), f.destination(),
                    f.departureTime(), f.arrivalTime(), f.priceInInr(),
                    f.availableSeats() - seats
                );
                flights.set(i, updated);
                double totalCost = seats * f.priceInInr();
                return "Booking confirmed! " + seats + " seat(s) booked on " + f.airline() + " (" + f.flightNumber()
                    + ") from " + f.origin() + " to " + f.destination() + ". Total paid: INR " + totalCost
                    + ". Remaining seats: " + updated.availableSeats();
            }
        }
        return "Flight " + flightNumber + " not found.";
    }
}
