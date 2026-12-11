package com.coworkhub.security;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Value("${JWT_SECRET:}") private String secret;
    @PostConstruct void validate() {
        if(!secret.isBlank() && secret.getBytes(StandardCharsets.UTF_8).length<32)
            throw new IllegalStateException("JWT_SECRET debe contener al menos 32 bytes");
    }
    @Bean SecretKey jwtKey() {
        byte[] bytes;
        if(secret.isBlank()) { bytes=new byte[32]; new SecureRandom().nextBytes(bytes); }
        else bytes=secret.getBytes(StandardCharsets.UTF_8);
        return new SecretKeySpec(bytes,"HmacSHA256");
    }
    @Bean JwtEncoder jwtEncoder(SecretKey key) { return NimbusJwtEncoder.withSecretKey(key).build(); }
    @Bean JwtDecoder jwtDecoder(SecretKey key) {
        var decoder=NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<Jwt>(new JwtTimestampValidator(Duration.ZERO),new JwtIssuerValidator("coworkhub")));
        return decoder;
    }
    @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
        var authorities=new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName("roles");
        authorities.setAuthorityPrefix("ROLE_");
        var converter=new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        http.csrf(c->c.disable())
            .sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a->a.requestMatchers("/auth/login","/actuator/health","/doc/**","/swagger-ui/**","/v3/api-docs/**","/","/index.html","/app.js","/styles.css","/favicon.ico","/error").permitAll().anyRequest().authenticated())
            .exceptionHandling(e->e.authenticationEntryPoint((req,res,ex)->writeError(res,401,"UNAUTHORIZED","Token ausente, inválido o vencido"))
                .accessDeniedHandler((req,res,ex)->writeError(res,403,"RN-13","No tiene permiso")))
            .oauth2ResourceServer(o->o.jwt(j->j.jwtAuthenticationConverter(converter))
                .authenticationEntryPoint((req,res,ex)->writeError(res,401,"UNAUTHORIZED","Token ausente, inválido o vencido"))
                .accessDeniedHandler((req,res,ex)->writeError(res,403,"RN-13","No tiene permiso")));
        return http.build();
    }
    private static void writeError(jakarta.servlet.http.HttpServletResponse response,int status,String code,String message) throws java.io.IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"error\":\""+message+"\",\"codigo\":\""+code+"\",\"timestamp\":\""+Instant.now()+"\"}");
    }
}
