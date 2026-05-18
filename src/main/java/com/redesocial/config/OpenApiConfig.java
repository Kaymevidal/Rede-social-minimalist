package com.redesocial.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
            .title("Rede Social Minimalista")
            .description("API RESTful para gerenciamento de usuarios, posts, follows e feed")
            .version("1.0.0"));
    }
}
