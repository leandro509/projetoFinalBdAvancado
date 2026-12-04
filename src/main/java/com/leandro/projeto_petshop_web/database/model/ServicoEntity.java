package com.leandro.projeto_petshop_web.database.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.ReadOnlyProperty;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.HashSet;
import java.util.Set;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Document(collection = "servicos")
public class ServicoEntity {
    @Id
    private Long servicoId;
    @Field("nome_servico")
    private String nomeServico;
    @Field("preco_servico")
    private Double preco;

    // Lado inverso do relacionamento: agendamentos cujo array "servicos" contém este id
    @ReadOnlyProperty
    @DocumentReference(lookup = "{ 'servicos' : ?#{#self._id} }", lazy = true)
    private Set<AgendamentoEntity> agendamentos = new HashSet<>();

    // Dois objetos com o mesmo id representam o mesmo serviço.
    // Sem isso, um Set<ServicoEntity> aceita o mesmo serviço repetido, porque
    // cada busca no MongoDB cria uma instância nova.
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ServicoEntity outro)) {
            return false;
        }
        return servicoId != null && servicoId.equals(outro.getServicoId());
    }

    @Override
    public int hashCode() {
        return servicoId != null ? servicoId.hashCode() : System.identityHashCode(this);
    }
}
