package com.coworkhub.presentation.controller;

import com.coworkhub.business.AuthService;
import com.coworkhub.persistence.entity.Role;
import com.coworkhub.presentation.dto.AuthDtos.*;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@io.swagger.v3.oas.annotations.tags.Tag(name = "Autenticación")
@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService service;
    public AuthController(AuthService service){this.service=service;}
    @PostMapping("/login") public LoginOutput login(@Valid @RequestBody LoginInput input){return service.login(input);}
    @GetMapping("/perfil") public Profile profile(@AuthenticationPrincipal Jwt jwt){
        return new Profile(jwt.getSubject(),Role.valueOf(jwt.getClaimAsStringList("roles").getFirst()),com.coworkhub.security.ResourceAccess.memberId(jwt));
    }
}


