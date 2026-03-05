package com.arthur.hostfully.infrastructure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

  @Bean
  public OpenAPI bookingApi() {
    return new OpenAPI().info(new Info().title("Hostfully Booking API")
        .description("Technical test implementation for booking and block management").version("1.0"));
  }

}
