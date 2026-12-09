package com.senai.chamadas.controller;

import com.senai.chamadas.dto.*;
import com.senai.chamadas.entity.StatusChamado;
import com.senai.chamadas.service.ReservaService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaResponseDTO cadastrar(
            @Valid @RequestBody ReservaRequestDTO dto
    ) {
        return reservaService.cadastrar(dto);
    }

    @GetMapping
    public List<ReservaResponseDTO> listar(
            @RequestParam(name = "salaId", required = false) Long salaId,
            @RequestParam(name = "status", required = false) StatusChamado status
    ) {
        return reservaService.listar(salaId, status);
    }

    @GetMapping("/{id}")
    public ReservaResponseDTO buscarPorId(
            @PathVariable("id") Long id
    ) {
        return reservaService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public ReservaResponseDTO atualizar(
            @PathVariable("id") Long id,
            @Valid @RequestBody ReservaRequestDTO dto
    ) {
        return reservaService.atualizar(id, dto);
    }

    @PatchMapping("/{id}/cancelamento")
    public ReservaCancelamentoDTO cancelar(
            @PathVariable("id") Long id
    ) {
        ReservaResponseDTO reserva = reservaService.cancelar(id);

        return new ReservaCancelamentoDTO(
                reserva.id(),
                reserva.responsavel(),
                reserva.status()
        );
    }
}
