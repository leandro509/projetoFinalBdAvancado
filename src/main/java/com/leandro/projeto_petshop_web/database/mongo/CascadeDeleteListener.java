package com.leandro.projeto_petshop_web.database.mongo;

import com.leandro.projeto_petshop_web.database.model.AgendamentoEntity;
import com.leandro.projeto_petshop_web.database.model.PetEntity;
import com.leandro.projeto_petshop_web.database.model.ServicoEntity;
import com.leandro.projeto_petshop_web.database.model.UsuarioEntity;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.mapping.event.AbstractMongoEventListener;
import org.springframework.data.mongodb.core.mapping.event.BeforeDeleteEvent;
import org.springframework.data.mongodb.core.query.BasicQuery;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

/**
 * O MongoDB não tem chaves estrangeiras nem cascade do JPA.
 * Este listener reproduz a remoção em cascata no sentido pai -> filhos:
 *  - remover usuário  -> remove os pets dele (e, por consequência, os agendamentos desses pets)
 *  - remover pet      -> remove os agendamentos do pet
 *  - remover serviço  -> retira o serviço da lista dos agendamentos que o usavam
 */
@Component
public class CascadeDeleteListener extends AbstractMongoEventListener<Object> {

    private final MongoOperations mongoOperations;

    public CascadeDeleteListener(@Lazy MongoOperations mongoOperations) {
        this.mongoOperations = mongoOperations;
    }

    @Override
    public void onBeforeDelete(BeforeDeleteEvent<Object> event) {
        Class<?> type = event.getType();
        if (type != UsuarioEntity.class && type != PetEntity.class && type != ServicoEntity.class) {
            return;
        }

        List<Long> ids = mongoOperations.findDistinct(
                new BasicQuery(event.getDocument()), "_id", event.getCollectionName(), Long.class);
        if (ids.isEmpty()) {
            return;
        }

        if (type == UsuarioEntity.class) {
            mongoOperations.remove(query(where("usuario").in(ids)), PetEntity.class);
        } else if (type == PetEntity.class) {
            mongoOperations.remove(query(where("pet").in(ids)), AgendamentoEntity.class);
        } else {
            mongoOperations.updateMulti(query(where("servicos").in(ids)),
                    new Update().pullAll("servicos", ids.toArray()),
                    AgendamentoEntity.class);
        }
    }
}
