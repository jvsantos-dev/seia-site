package com.projeto.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

    @NotBlank(message = "Username e obrigatorio")
    private String username;

    @NotBlank(message = "Password e obrigatorio")
    private String password;
}
