package com.leandro.projeto_petshop_web.database.repository;

import com.leandro.projeto_petshop_web.database.model.ServicoEntity;

import java.util.Optional;

public interface ServicoRepository extends BaseRepository<ServicoEntity, Long> {
    Optional<ServicoEntity> findByNomeServico(String nomeServico);
}
