package com.abcbank.negotiatedrates;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.web.client.RestTemplate;

import com.abcbank.negotiatedrates.config.AppConfigProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppConfigProperties.class)
public class NegotiatedratesApplication {

	@Bean
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}

	public static void main(String[] args) {
		SpringApplication.run(NegotiatedratesApplication.class, args);
	}
}