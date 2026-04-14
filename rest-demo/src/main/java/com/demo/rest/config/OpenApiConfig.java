package com.demo.rest.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("REST Demo API")
                        .description("""
                                Progressive demo of Zalando RESTful API Guidelines.
                                Each package covers a specific topic area:
                                - **uridesign** — URI structure, resource naming, HTTP methods & status codes
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("REST Demo")
                                .email("demo@example.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .servers(List.of(new Server()
                        .url("https://localhost:8080")
                        .description("REST Demo API")));
    }
}
