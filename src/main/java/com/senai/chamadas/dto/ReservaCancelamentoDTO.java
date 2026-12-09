package com.senai.chamadas.dto;

import com.senai.chamadas.entity.StatusChamado;

public record ReservaCancelamentoDTO(

        Long id,
        String responsavel,
        StatusChamado status

) {}