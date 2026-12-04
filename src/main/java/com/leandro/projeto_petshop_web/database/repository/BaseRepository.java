package com.leandro.projeto_petshop_web.database.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.NoRepositoryBean;

/**
 * Base comum dos repositórios MongoDB.
 * Mantém o método getReferenceById(), que existia no JpaRepository e é usado pelos services,
 * para que a camada de serviço não precise ser alterada na migração.
 */
@NoRepositoryBean
public interface BaseRepository<T, ID> extends MongoRepository<T, ID> {

    default T getReferenceById(ID id) {
        return findById(id).orElseThrow();
    }
}
