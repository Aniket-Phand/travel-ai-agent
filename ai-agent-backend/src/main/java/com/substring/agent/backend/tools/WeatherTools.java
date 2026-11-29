package com.substring.agent.backend.tools;

import java.util.Map;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import com.substring.agent.backend.model.WeatherInfo;

@Component
public class WeatherTools {

    private final Map<String, WeatherInfo> weatherData = Map.of(
        "pune", new WeatherInfo("Pune", "Pleasant & Sunny", 27.5, 45, "Ideal weather for sightseeing and outdoor travel."),
        "mumbai", new WeatherInfo("Mumbai", "Warm & Humid", 31.0, 74, "Carry light cotton clothing and stay hydrated."),
        "delhi", new WeatherInfo("Delhi", "Cool & Clear", 21.0, 40, "Pleasant daytime weather; carry a light jacket for evenings."),
        "goa", new WeatherInfo("Goa", "Sunny & Breezy", 30.5, 68, "Great beach weather; apply sunscreen."),
        "bengaluru", new WeatherInfo("Bengaluru", "Partly Cloudy", 24.0, 55, "Comfortable weather all day."),
        "jaipur", new WeatherInfo("Jaipur", "Clear Sky", 25.0, 35, "Great weather for fort tours and outdoor excursions."),
        "dubai", new WeatherInfo("Dubai", "Sunny & Warm", 29.0, 50, "Pleasant winter sun; great for desert safaris and city tours.")
    );

    @Tool(description = "Get the current weather forecast and travel advisory for a destination city")
    public WeatherInfo getWeatherByCity(
        @ToolParam(description = "City name, e.g., Pune, Mumbai, Delhi, Goa, Bengaluru, Jaipur, Dubai") String city
    ) {
        System.out.println("Calling getWeatherByCity Tool: " + city);
        if (city == null || city.isBlank()) {
            return new WeatherInfo("Unknown", "Unavailable", 0.0, 0, "Please specify a valid city name.");
        }

        WeatherInfo info = weatherData.get(city.trim().toLowerCase());
        if (info == null) {
            return new WeatherInfo(city, "Data Not Available", 0.0, 0, "No weather forecast found for " + city + ".");
        }
        return info;
    }
}
