package com.senai.chamadas.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record ChamadoRequestDTO(

        @NotBlank
        @Size(max = 255)
        String titulo,

        @NotBlank
        @Size(max = 600)
        String descricao,

        @NotNull
        LocalDateTime dataHoraAbertura,

        @NotBlank
        @Size(max = 255)
        String localizacao,

        @NotBlank
        @Size(max = 255)
        String finalidade,

        @NotNull
        Long salaId

) {}