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

    @Override
    public boolean equals(Object obj) {

        if(this.data.equals(((AgendamentoEntity)obj).data)) {
            return true;
        }

        return super.equals(obj);
    }
}
