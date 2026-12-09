
package com.senai.chamadas.controller;

import com.senai.chamadas.dto.SalaRequestDTO;
import com.senai.chamadas.dto.SalaResponseDTO;
import com.senai.chamadas.service.SalaService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/salas")
public class SalaController {

    private final SalaService salaService;

    public SalaController(SalaService salaService) {
        this.salaService = salaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SalaResponseDTO cadastrar(
            @Valid @RequestBody SalaRequestDTO dto
    ) {
        return salaService.cadastrar(dto);
    }

    @GetMapping
    public List<SalaResponseDTO> listar() {

        return salaService.listar();
    }

    @GetMapping("/{id}")
    public SalaResponseDTO buscarPorId(
            @PathVariable("id") Long id
    ) {
        return salaService.buscarPorId(id);
    }
}
