package com.leandro.projeto_petshop_web.database.repository;

import com.leandro.projeto_petshop_web.database.model.UsuarioEntity;

import java.util.Optional;

public interface UsuarioRepository extends BaseRepository<UsuarioEntity, Long> {
    Optional<UsuarioEntity> findByEmail (String email) ;
}
