package com.senai.chamadas.repository;

import com.senai.chamadas.entity.Chamado;
import com.senai.chamadas.entity.StatusChamado;
import com.senai.chamadas.entity.Prioridade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ChamadoRepository extends JpaRepository<Chamado, Long> {

    List<Chamado> findByCategoriaId(Long categoriaId);

    List<Chamado> findByStatus(StatusChamado status);

    List<Chamado> findByPrioridade (Prioridade prioridade);

    List<Chamado> findByCategoriaIdAndStatusAndPrioridade(
            Long categoriaId,
            StatusChamado status,
            Prioridade prioridade
    );

       boolean existsByCategoriaIdAndStatusAndDataHoraAberturaAndIdNot(
        Long categoriaId,
        StatusChamado staus,
        LocalDateTime abertura,
        Long id
    );
}
