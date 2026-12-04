package com.masterforge.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI masterForgeOpenApi() {
        return new OpenAPI().info(new Info()
                .title("MasterForge API")
                .version("v1")
                .description("REST API for the MasterForge learning platform."));
    }
}
