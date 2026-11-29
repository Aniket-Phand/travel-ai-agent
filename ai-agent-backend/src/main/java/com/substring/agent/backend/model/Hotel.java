package com.substring.agent.backend.model;

import java.util.List;

public record Hotel(
    String hotelId,
    String name,
    String city,
    double rating,
    double pricePerNightInInr,
    int availableRooms,
    List<String> amenities
) {}
