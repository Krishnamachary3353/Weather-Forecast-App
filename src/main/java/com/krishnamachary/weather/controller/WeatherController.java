package com.krishnamachary.weather.controller;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class WeatherController {

    @Value("${weather.api.key}")
    private String apiKey;

    @GetMapping("/weather")
    public Map<String, Object> getWeather(@RequestParam String city) {
        RestTemplate restTemplate = new RestTemplate();

        // 1️⃣ Get latitude & longitude for the city
        String geoUrl = String.format(
                "http://api.openweathermap.org/geo/1.0/direct?q=%s&limit=1&appid=%s",
                city, apiKey
        );
        String geoResponse = restTemplate.getForObject(geoUrl, String.class);
        JSONArray geoArray = new JSONArray(geoResponse);

        if (geoArray.isEmpty()) {
            throw new RuntimeException("City not found: " + city);
        }

        double lat = geoArray.getJSONObject(0).getDouble("lat");
        double lon = geoArray.getJSONObject(0).getDouble("lon");

        // 2️⃣ Get 5-day forecast in 3-hour intervals
        String forecastUrl = String.format(
                "https://api.openweathermap.org/data/2.5/forecast?lat=%f&lon=%f&units=metric&appid=%s",
                lat, lon, apiKey
        );
        String forecastResponse = restTemplate.getForObject(forecastUrl, String.class);
        JSONObject forecastJson = new JSONObject(forecastResponse);
        JSONArray list = forecastJson.getJSONArray("list");

        // 3️⃣ Take the next 12 readings (≈ 36 hours ahead)
        List<Map<String, Object>> hourlyData = new ArrayList<>();
        for (int i = 0; i < 12 && i < list.length(); i++) {
            JSONObject item = list.getJSONObject(i);
            Map<String, Object> tempEntry = new HashMap<>();
            tempEntry.put("time", item.getString("dt_txt"));
            tempEntry.put("temperature", item.getJSONObject("main").getDouble("temp"));
            hourlyData.add(tempEntry);
        }

        // 4️⃣ Final response
        Map<String, Object> response = new HashMap<>();
        response.put("city", city);
        response.put("hourlyData", hourlyData);

        return response;
    }
}
