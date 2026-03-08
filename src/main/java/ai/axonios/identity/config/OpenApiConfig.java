package ai.axonios.identity.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI axoniosIdentityOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Axonios Identity & Access API")
                        .description("API do bounded context Identity & Access — Autenticação, perfil e gestão de usuários. " +
                                "Rotas protegidas requerem Bearer JWT e header X-Tenant-Id.")
                        .version("1.0.0")
                        .contact(new Contact().name("Axonios").email("comercial@axonios.ai")))
                .components(new Components()
                        .addSecuritySchemes("BearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")));
    }
}
