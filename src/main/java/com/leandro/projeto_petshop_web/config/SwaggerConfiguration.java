package com.leandro.projeto_petshop_web.config;

import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.OpenAPI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfiguration {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Sistema PetShop")
                .version("1.0.0")
                .description("Documentação de um sistema simples de petshop.")
        );
    }

}
