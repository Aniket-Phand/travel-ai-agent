package com.substring.agent.backend.model;

public record Flight(
    String flightNumber,
    String airline,
    String origin,
    String destination,
    String departureTime,
    String arrivalTime,
    double priceInInr,
    int availableSeats
) {}
