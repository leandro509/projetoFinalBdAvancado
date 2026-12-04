package com.leandro.projeto_petshop_web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.List;


@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter

public class ServicoDto {

    // Id gerado pelo banco: aparece nas respostas e é ignorado se vier no corpo da requisição
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotBlank
    private String nomeServico;
    @NotNull
    private Double preco;
    private List<Long> agendamentosIds;
}
