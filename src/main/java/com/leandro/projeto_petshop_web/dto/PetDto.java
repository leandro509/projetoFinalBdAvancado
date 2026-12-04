package com.leandro.projeto_petshop_web.dto;

import com.leandro.projeto_petshop_web.enums.SexoPet;
import com.leandro.projeto_petshop_web.enums.TipoPet;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.List;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PetDto {

    // Id gerado pelo banco: aparece nas respostas e é ignorado se vier no corpo da requisição
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;


    @NotNull
    private Long usuarioId;
    @NotBlank
    private String nome;
    @NotBlank
    private String raca;
    @NotNull
    private TipoPet tipo;
    @NotNull
    private SexoPet sexo;

    private List<Long> agendamentosIds;
}
