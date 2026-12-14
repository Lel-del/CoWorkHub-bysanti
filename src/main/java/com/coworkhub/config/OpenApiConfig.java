package com.coworkhub.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.media.*;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;
import java.util.Map;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI api() {
        return new OpenAPI()
            .info(new Info().title("CoWorkHub API").version("1.0").description("Gestión de coworking, miembros y reservas"))
            .components(new Components().addSecuritySchemes("Bearer",new SecurityScheme()
                .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
            .addSecurityItem(new SecurityRequirement().addList("Bearer"));
    }

    @Bean GroupedOpenApi grupoAuth() { return GroupedOpenApi.builder().group("01-autenticacion").pathsToMatch("/auth/**").build(); }
    @Bean GroupedOpenApi grupoCatalogos() { return GroupedOpenApi.builder().group("02-catalogos")
        .pathsToMatch("/api/sedes/**","/api/salas/**","/api/equipamientos/**","/api/servicios-adicionales/**","/api/planes/**").build(); }
    @Bean GroupedOpenApi grupoMiembros() { return GroupedOpenApi.builder().group("03-miembros").pathsToMatch("/api/miembros/**").build(); }
    @Bean GroupedOpenApi grupoReservas() { return GroupedOpenApi.builder().group("04-reservas")
        .pathsToMatch("/api/reservas/**","/api/disponibilidad/**").build(); }

    @Bean
    OpenApiCustomizer commonResponses() {
        return api -> api.getPaths().forEach((path,item)->item.readOperations().forEach(operation->{
            boolean publicEndpoint=path.equals("/auth/login") || path.equals("/actuator/health");
            if(publicEndpoint) operation.setSecurity(List.of());
            if(operation.getSummary()==null) operation.setSummary(operation.getOperationId());
            Map<String,String> errors=Map.of("400","Datos inválidos","401","No autenticado",
                "403","Sin permiso","404","No encontrado","409","Regla de negocio o duplicado");
            errors.forEach((code,description)->{
                if(!operation.getResponses().containsKey(code)) {
                    var schema=new ObjectSchema().addProperty("error",new StringSchema())
                        .addProperty("codigo",new StringSchema()).addProperty("timestamp",new StringSchema().format("date-time"));
                    operation.getResponses().addApiResponse(code,new ApiResponse().description(description)
                        .content(new Content().addMediaType("application/json",new MediaType().schema(schema)
                            .example(Map.of("error",description,"codigo",code.equals("409")?"RN-01":code,
                                "timestamp","2030-06-03T13:00:00Z")))));
                }
            });
        }));
    }
}
