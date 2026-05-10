package com.icesi.activity.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        SecurityScheme bearerScheme = new SecurityScheme()
                .name("bearerAuth")
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("Token JWT. Obténlo con POST /api/auth/login y pégalo aquí (sin el prefijo 'Bearer ').");

        return new OpenAPI()
                .info(new Info()
                        .title("Icesi Activa — REST API")
                        .description("""
                                API REST de la plataforma de actividad física universitaria **Icesi Activa**.

                                Gestiona usuarios, roles, ejercicios, rutinas, eventos, sesiones de entrenamiento,
                                progreso, asignaciones de entrenadores, recomendaciones, mensajes, notificaciones y reportes.

                                **Autenticación:** JWT Bearer token. Usa el endpoint `POST /api/auth/login` para obtener
                                tu token y luego haz clic en **Authorize** para ingresarlo.
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Universidad Icesi — Bienestar Universitario")
                                .email("bienestar@icesi.edu.co")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Desarrollo local")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", bearerScheme));
    }
}
