package com.senai.chamadas.dto;

import jakarta.validation.constraints.*;

public record SalaRequestDTO(

        @NotBlank
        @Size(max = 255)
        String nome,

        @NotBlank
        @Size(max = 255)
        String localizacao,

        @NotNull
        @Positive
        Integer capacidade,

        @NotNull
        Boolean ativa

) {}