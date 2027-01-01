package com.example.notes.core.web.rest;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class OpenAPIConfiguration {

    private static final String BASIC = "basic";

    @Bean
    OpenAPI openAPI() {
        Info info = new Info().title("Notes").version("1");
        SecurityScheme basicScheme = new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme(BASIC);
        Components components = new Components().addSecuritySchemes(BASIC, basicScheme);
        SecurityRequirement basicRequirement = new SecurityRequirement().addList(BASIC);
        return new OpenAPI().info(info).components(components).addSecurityItem(basicRequirement);
    }
}
