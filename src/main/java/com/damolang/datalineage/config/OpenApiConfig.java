package com.damolang.datalineage.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI dataLineageOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("DataLineage API")
                        .version("0.1.0")
                        .description("""
                                RESTful metadata and lineage service for data platforms.
                                Tracks data sources, pipelines, runs, column-level lineage, and quality checks.
                                """)
                        .contact(new Contact().name("Damola").url("https://github.com/DamolaNG"))
                        .license(new License().name("MIT")));
    }
}
21