package com.leandro.projeto_petshop_web.dto;

import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AgendamentoDto {

    // Id gerado pelo banco: aparece nas respostas e é ignorado se vier no corpo da requisição
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;


    @NotNull
    private LocalDateTime data;
    @NotNull
    private Long petId;
    @NotNull
    private List<Long> servicoIds;
}
