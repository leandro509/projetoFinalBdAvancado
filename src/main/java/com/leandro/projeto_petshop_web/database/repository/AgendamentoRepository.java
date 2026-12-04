package com.leandro.projeto_petshop_web.database.repository;

import com.leandro.projeto_petshop_web.database.model.AgendamentoEntity;
import org.springframework.data.mongodb.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface AgendamentoRepository extends BaseRepository<AgendamentoEntity, Long> {
    // O pet é guardado como id dentro do agendamento ({ pet: 1 }), por isso a consulta é explícita
    @Query("{ 'data' : ?0, 'pet' : ?1 }")
    List<AgendamentoEntity> findByDataAndPetPetId(LocalDateTime data, Long petId);
}
