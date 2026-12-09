package com.senai.chamadas.dto;

public record SalaResponseDTO(

        Long id,
        String nome,
        String localizacao,
        Integer capacidade,
        Boolean ativa
) {}
