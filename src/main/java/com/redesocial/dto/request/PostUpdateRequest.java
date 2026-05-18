package com.redesocial.dto.request;

import jakarta.validation.constraints.Size;

public record PostUpdateRequest(

    @Size(min = 1, max = 280, message = "Post pode ter no maximo 280 caracteres")
    String content,

    String imageUrl
) {}
