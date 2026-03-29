package com.mcp.weatherservice;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class WeatherserviceApplication {

	public static void main(String[] args) {
		SpringApplication.run(WeatherserviceApplication.class, args);
	}

	@Bean
	public ToolCallbackProvider Datetools(DateandTimeService dateandTimeService){
		return MethodToolCallbackProvider.builder().toolObjects(dateandTimeService).build();
	}


}
