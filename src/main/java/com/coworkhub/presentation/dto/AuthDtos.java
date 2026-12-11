package com.coworkhub.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import com.coworkhub.persistence.entity.Role;

public final class AuthDtos {
    private AuthDtos(){}
    public record LoginInput(@NotBlank String username,@NotBlank String password){}
    public record LoginOutput(String token,long expiresIn){}
    public record Profile(String usuario,Role rol,Long miembroId){}
}
