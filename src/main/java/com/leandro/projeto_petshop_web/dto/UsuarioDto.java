package com.leandro.projeto_petshop_web.dto;

import com.leandro.projeto_petshop_web.enums.Roles;
import jakarta.validation.constraints.NotBlank;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UsuarioDto {

    // Id gerado pelo banco: aparece nas respostas e é ignorado se vier no corpo da requisição
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotBlank
    private String nome;
    private List<Long> petIds;
    @NotBlank
    private String email;
    // A senha só é recebida (cadastro/atualização) e nunca é devolvida nas respostas
    @NotBlank
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String senha;
    @NotBlank
    private String numeroTelefone;
    private Set<String> roles;
}
