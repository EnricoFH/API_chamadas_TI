package com.senai.chamadas.service;

import com.senai.chamadas.dto.*;
import com.senai.chamadas.entity.*;
import com.senai.chamadas.repository.ChamadoRepository;
import com.senai.chamadas.repository.SalaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class ReservaService {

    private final ChamadoRepository reservaRepository;
    private final SalaRepository salaRepository;

    public ReservaService(
            ChamadoRepository reservaRepository,
            SalaRepository salaRepository
    ) {
        this.reservaRepository = reservaRepository;
        this.salaRepository = salaRepository;
    }

    private Reserva encontrarReserva(Long id) {

        return reservaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Reserva não encontrada"
                ));
    }

    private ReservaResponseDTO converterParaDTO(Reserva reserva) {

        SalaResumoDTO salaDTO = new SalaResumoDTO(
                reserva.getSala().getId(),
                reserva.getSala().getNome(),
                reserva.getSala().getLocalizacao()
        );

        return new ReservaResponseDTO(
                reserva.getId(),
                reserva.getResponsavel(),
                reserva.getEmailResponsavel(),
                reserva.getQuantidadeParticipantes(),
                reserva.getDataHoraInicio(),
                reserva.getDataHoraFim(),
                reserva.getFinalidade(),
                reserva.getStatus(),
                salaDTO
        );
    }

    private void preencherReserva(
            Reserva reserva,
            ReservaRequestDTO dto,
            Sala sala
    ) {

        reserva.setResponsavel(dto.responsavel());
        reserva.setEmailResponsavel(dto.emailResponsavel());
        reserva.setQuantidadeParticipantes(dto.quantidadeParticipantes());
        reserva.setDataHoraInicio(dto.dataHoraInicio());
        reserva.setDataHoraFim(dto.dataHoraFim());
        reserva.setFinalidade(dto.finalidade());
        reserva.setSala(sala);
    }


    private Sala validarReserva(
            ReservaRequestDTO dto,
            Long reservaId
    ) {

        Sala sala = salaRepository.findById(dto.salaId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Sala não encontrada"
                ));

        if (!sala.getAtiva()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A sala está inativa"
            );
        }

        if (dto.quantidadeParticipantes() > sala.getCapacidade()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Capacidade da sala excedida"
            );
        }

        if (!dto.dataHoraInicio().isBefore(dto.dataHoraFim())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O início deve ser anterior ao fim"
            );
        }

        boolean conflito;

        if (reservaId == null) {

            conflito = reservaRepository
                    .existsBySalaIdAndStatusAndDataHoraInicioLessThanAndDataHoraFimGreaterThan(
                            sala.getId(),
                            StatusChamado.AGENDADA,
                            dto.dataHoraFim(),
                            dto.dataHoraInicio()
                    );

        } else {

            conflito = reservaRepository
                    .existsBySalaIdAndStatusAndDataHoraInicioLessThanAndDataHoraFimGreaterThanAndIdNot(
                            sala.getId(),
                            StatusChamado.AGENDADA,
                            dto.dataHoraFim(),
                            dto.dataHoraInicio(),
                            reservaId
                    );
        }

        if (conflito) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Já existe uma reserva nesse horário"
            );
        }

        return sala;
    }

    public ReservaResponseDTO cadastrar(ReservaRequestDTO dto) {

        Sala sala = validarReserva(dto, null);

        Reserva reserva = new Reserva();

        preencherReserva(reserva, dto, sala);

        reserva.setStatus(StatusChamado.AGENDADA);

        Reserva reservaSalva = reservaRepository.save(reserva);

        return converterParaDTO(reservaSalva);
    }

    public List<ReservaResponseDTO> listar(
            Long salaId,
            StatusChamado status
    ) {

        List<Reserva> reservas;

        if (salaId != null && status != null) {

            reservas = reservaRepository
                    .findBySalaIdAndStatus(salaId, status);

        } else if (salaId != null) {

            reservas = reservaRepository.findBySalaId(salaId);

        } else if (status != null) {

            reservas = reservaRepository.findByStatus(status);

        } else {

            reservas = reservaRepository.findAll();
        }

        return reservas.stream()
                .map(this::converterParaDTO)
                .toList();
    }

    public ReservaResponseDTO buscarPorId(Long id) {

        Reserva reserva = encontrarReserva(id);

        return converterParaDTO(reserva);
    }

    public ReservaResponseDTO atualizar(
            Long id,
            ReservaRequestDTO dto
    ) {

        Reserva reserva = encontrarReserva(id);

        Sala sala = validarReserva(dto, id);

        preencherReserva(reserva, dto, sala);

        Reserva reservaAtualizada = reservaRepository.save(reserva);

        return converterParaDTO(reservaAtualizada);
    }

    public ReservaResponseDTO cancelar(Long id) {

        Reserva reserva = encontrarReserva(id);

        if (reserva.getStatus() == StatusChamado.CANCELADA) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A reserva já está cancelada"
            );
        }

        if (reserva.getStatus() == StatusChamado.CONCLUIDA) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Não é possível cancelar uma reserva concluída"
            );
        }

        reserva.setStatus(StatusChamado.CANCELADA);

        Reserva reservaCancelada = reservaRepository.save(reserva);

        return converterParaDTO(reservaCancelada);
    }


}