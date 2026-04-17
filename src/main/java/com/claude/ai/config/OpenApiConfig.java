package com.claude.ai.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI employeeManagementOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Employee Management API")
                        .description("REST API for managing employees with company details and salary classification (HIGH/MEDIUM/LOW)")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Person Management Team")
                                .email("mksuvid@hotmail.com")));
    }
}
