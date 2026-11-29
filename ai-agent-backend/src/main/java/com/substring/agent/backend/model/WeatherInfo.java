package com.substring.agent.backend.model;

public record WeatherInfo(
    String city,
    String condition,
    double temperatureCelsius,
    int humidityPercent,
    String travelAdvisory
) {}
