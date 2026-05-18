package com.redesocial.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PostCreateRequest(

    @NotBlank(message = "Conteudo e obrigatorio")
    @Size(max = 280, message = "Post pode ter no maximo 280 caracteres")
    String content,

    String imageUrl,

    @NotNull(message = "authorId e obrigatorio")
    Long authorId
) {}
