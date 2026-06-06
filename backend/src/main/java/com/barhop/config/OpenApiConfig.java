package com.barhop.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI barHopOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("BarHop API")
                        .description("REST API for the BarHop application — bar map and events. " +
                                "Events are always scoped to a bar: POST /api/bars/{barId}/events.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("BarHop Team")
                                .email("team@barhop.local")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local development server")
                ));
    }
}