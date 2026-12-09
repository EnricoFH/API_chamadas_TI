package com.senai.chamadas.dto;

import com.senai.chamadas.entity.StatusChamado;
import java.time.LocalDateTime;

public record ReservaResponseDTO(

        Long id,
        String responsavel,
        String emailResponsavel,
        Integer quntidadeParticipantes,
        LocalDateTime dataHoraInicio,
        LocalDateTime dataHoraFim,
        String finalidade,
        StatusChamado status,
        SalaResumoDTO sala
) {
}
