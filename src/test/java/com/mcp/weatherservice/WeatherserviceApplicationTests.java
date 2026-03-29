package com.mcp.weatherservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class WeatherserviceApplicationTests {

	@Autowired
	private DateandTimeService dateandTimeService;

	@Test
	void contextLoads() {
		dateandTimeService.getweather(12.9719, 77.5937);
	}

}
