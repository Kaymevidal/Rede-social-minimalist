package com.redesocial.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserCreateRequest(

    @NotBlank(message = "Username e obrigatorio")
    @Size(min = 3, max = 50, message = "Username deve ter entre 3 e 50 caracteres")
    // Apenas letras, numeros, ponto e underscore
    @Pattern(regexp = "^[a-zA-Z0-9._]+$", message = "Username invalido: use apenas letras, numeros, ponto e underscore")
    String username,

    @NotBlank(message = "Email e obrigatorio")
    @Email(message = "Email invalido")
    String email,

    @NotBlank(message = "Senha e obrigatoria")
    @Size(min = 6, max = 100, message = "Senha deve ter no minimo 6 caracteres")
    String password,

    @Size(max = 300, message = "Bio pode ter no maximo 300 caracteres")
    String bio,

    String avatarUrl
) {}
