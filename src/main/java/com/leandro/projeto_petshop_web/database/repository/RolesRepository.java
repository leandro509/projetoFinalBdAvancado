package com.leandro.projeto_petshop_web.database.repository;


import com.leandro.projeto_petshop_web.database.model.RolesEntity;

import java.util.Optional;

public interface RolesRepository extends BaseRepository<RolesEntity, Integer> {
    Optional<RolesEntity> findByNome(String nome);
}
