package com.speckit.hello.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI helloOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Hello Speckit API")
                .version("1.0.0")
                .description("Simple greeting service."));
    }
}
