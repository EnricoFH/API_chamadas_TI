package com.senai.chamadas.service;

import com.senai.chamadas.dto.SalaRequestDTO;
import com.senai.chamadas.dto.SalaResponseDTO;
import com.senai.chamadas.entity.Sala;
import com.senai.chamadas.repository.SalaRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SalaService {

    private final SalaRepository salaRepository;

    public SalaService(SalaRepository salaRepository) {
        this.salaRepository = salaRepository;
    }

    public SalaResponseDTO cadastrar(SalaRequestDTO dto) {

        Sala sala = new Sala();

        sala.setNome(dto.nome());
        sala.setLocalizacao(dto.localizacao());
        sala.setCapacidade(dto.capacidade());
        sala.setAtiva(dto.ativa());

        Sala salaSalva = salaRepository.save(sala);

        return converterParaDTO(salaSalva);
    }

    public List<SalaResponseDTO> listar() {

        return salaRepository.findAll()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    public SalaResponseDTO buscarPorId(Long id) {

        Sala sala = salaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Sala não encontrada"
                ));

        return converterParaDTO(sala);
    }

    private SalaResponseDTO converterParaDTO(Sala sala){

        return new SalaResponseDTO(
                sala.getId(),
                sala.getNome(),
                sala.getLocalizacao(),
                sala.getCapacidade(),
                sala.getAtiva()
        );
    }
}
