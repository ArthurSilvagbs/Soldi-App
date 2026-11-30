package com.github.ArthurSilvagbs.SoldiAPI.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

   @Bean
   public OpenAPI soldiOpenApi() {
      return new OpenAPI()
         .info(new Info()
            .title("Soldi API")
            .version("1.0.0")
            .description("API para registro e controle de gastos e renda. Para testar rotas protegidas, faça login em /auth/login e informe o JWT em Authorize."))
         .schemaRequirement("bearerAuth", new SecurityScheme()
            .type(SecurityScheme.Type.HTTP)
            .scheme("bearer")
            .bearerFormat("JWT")
            .description("Token retornado pelo login, sem o prefixo Bearer."));
   }
}
