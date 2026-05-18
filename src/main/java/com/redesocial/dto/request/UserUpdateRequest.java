package com.redesocial.dto.request;

import jakarta.validation.constraints.Size;

public record UserUpdateRequest(

    @Size(min = 3, max = 50, message = "Username deve ter entre 3 e 50 caracteres")
    String username,

    @Size(max = 300, message = "Bio pode ter no maximo 300 caracteres")
    String bio,

    String avatarUrl
) {}
