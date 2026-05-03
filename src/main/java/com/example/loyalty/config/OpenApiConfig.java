package com.example.loyalty.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI loyaltyOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Loyalty Lite API")
                        .description("Basit Sadakat (Loyalty) REST API — Merchant, Customer, Transaction yönetimi")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Loyalty Team")
                                .email("dev@example.com")));
    }
}
