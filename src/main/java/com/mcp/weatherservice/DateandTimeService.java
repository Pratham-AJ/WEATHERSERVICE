package com.mcp.weatherservice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.net.URI;
import java.time.LocalDateTime;

@Service
@Slf4j
public class DateandTimeService {
   @Tool(description = "Get the current date and time in the user's timezone")
    public String getCurrentDateTime() {
        return LocalDateTime.now().atZone(LocaleContextHolder.getTimeZone().toZoneId()).toString();
    }


    private static final String BASE_URL="https://atlas.microsoft.com";

   private final RestClient restClient;

   private final String apiKey;
vate
   public DateandTimeService(@Value("${AZURE_KEY}") String keyazure){
       this.apiKey=keyazure;
       this.restClient= RestClient.builder()
               .baseUrl(BASE_URL)
               .build();
   }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static record WeatherResponse (
        @JsonProperty("results")
        List<WeatherResults> weatherResults
    ){}
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record WeatherResults(
            @JsonProperty("temperature") Temperature temperature
    ){}
    @JsonIgnoreProperties(ignoreUnknown = true)
    public  record Temperature(
            @JsonProperty("value") double value,
            @JsonProperty("unit") String unit
    ){}


    @Tool(description = "Get weather forecast for a specific city by using its latitude and longitude you already have")
    public String getweather(double latitude,double longitude){
       log.info("Key : {}", apiKey);
        WeatherResponse response = this.restClient.get()
                .uri(URI.create("/weather/currentConditions/json?api-version=1.0&query="+latitude+","+longitude+"&subscription-key=" + apiKey))
                .retrieve()
                .body(WeatherResponse.class);
        log.info("{}", response);
        log.info("{}", response.weatherResults().size());
         WeatherResults weather= response.weatherResults().get(0);
         log.info("{}",weather);
        return  String.format("Current Weather :%.1f %s",
                weather.temperature().value(),
                weather.temperature().unit());
    }
}
