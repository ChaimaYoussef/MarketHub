package com.markethub.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI marketHubOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("MarketHub API")
                        .description("REST API for the MarketHub B2C Marketplace and C2C Rental Platform")
                        .version("v1")
                        .contact(new Contact().name("MarketHub Engineering Team")));
    }
}
