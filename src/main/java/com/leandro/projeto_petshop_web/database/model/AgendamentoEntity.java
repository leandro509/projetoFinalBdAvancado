package com.leandro.projeto_petshop_web.database.model;


import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

@Document(collection = "agendamentos")
public class AgendamentoEntity {

    // Id numérico gerado pelo SequenceIdListener (equivalente ao IDENTITY do Postgres)
    @Id
    private Long id;

    private LocalDateTime data;

    // Guarda apenas o id do pet no documento: { pet: 1 }
    @DocumentReference(lazy = true)
    private PetEntity pet;

    // Guarda a lista de ids dos serviços: { servicos: [1, 2] } (substitui a tabela agendamentos_servicos)
    @DocumentReference
    private Set<ServicoEntity> servicos =  new HashSet<>();

    // Mesma regra de ServicoEntity e RolesEntity: agendamentos com o mesmo id são o mesmo agendamento.
    // O equals antigo comparava só a data (agendamentos de pets diferentes no mesmo horário ficavam "iguais"),
    // não tinha hashCode e quebrava com null ou outro tipo de objeto.
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof AgendamentoEntity outro)) {
            return false;
        }
        return id != null && id.equals(outro.getId());
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : System.identityHashCode(this);
    }
}
