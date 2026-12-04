package com.leandro.projeto_petshop_web.dto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

/**
 * Itens 3 e 8: confere como o UsuarioDto vira JSON, com o mesmo conversor usado pela API.
 * - a senha nunca sai na resposta;
 * - o id sai na resposta, mas é ignorado se vier no corpo da requisição.
 */
class UsuarioDtoJsonTest {

    @RestController
    static class ControllerFalso {
        @GetMapping("/teste/usuario")
        UsuarioDto usuario() {
            return UsuarioDto.builder().id(1L).nome("Leandro").email("leandro@email.com")
                    .senha("segredo").numeroTelefone("11999999999").build();
        }

        // Devolve o que o Jackson leu do corpo, para conferir id e senha recebidos
        @PostMapping("/teste/usuario")
        String recebe(@RequestBody UsuarioDto dto) {
            return "id=" + dto.getId() + ";senha=" + dto.getSenha();
        }
    }

    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ControllerFalso()).build();
    }

    @Test
    void resposta_temIdESemSenha() throws Exception {
        mockMvc.perform(get("/teste/usuario"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    void requisicao_ignoraIdERecebeSenha() throws Exception {
        mockMvc.perform(post("/teste/usuario")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\": 99, \"nome\": \"Leandro\", \"email\": \"leandro@email.com\", \"senha\": \"123456\", \"numeroTelefone\": \"11999999999\"}"))
                .andExpect(content().string("id=null;senha=123456"));
    }
}
