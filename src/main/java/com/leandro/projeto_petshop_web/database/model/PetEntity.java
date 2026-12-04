package com.leandro.projeto_petshop_web.database.model;


import com.leandro.projeto_petshop_web.enums.SexoPet;
import com.leandro.projeto_petshop_web.enums.TipoPet;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.ReadOnlyProperty;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.HashSet;
import java.util.Set;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "pets")
public class PetEntity {

    @Id
    private Long petId;
    private String nome;
    private String raca;
    @Field("tipo_pet")
    private TipoPet tipo;
    @Field("sexo_pet")
    private SexoPet sexo;

    // Guarda apenas o id do usuário dono: { usuario: 1 }
    @DocumentReference(lazy = true)
    private UsuarioEntity usuario;

    // Lado inverso (equivalente ao mappedBy): não é gravado, é buscado em "agendamentos" pelo campo pet
    @ReadOnlyProperty
    @DocumentReference(lookup = "{ 'pet' : ?#{#self._id} }", lazy = true)
    private Set<AgendamentoEntity> agendamentos = new HashSet<>();
}
