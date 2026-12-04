package com.leandro.projeto_petshop_web.handler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.NoSuchElementException;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Correção 3: exceções do banco devem virar respostas 400/404 com o ErrorResponse,
 * e não erro 500. Usa um controller falso, sem subir a aplicação nem o MongoDB.
 */
class GlobalExceptionHandlerTest {

    @RestController
    static class ControllerFalso {
        @GetMapping("/teste/duplicado")
        void duplicado() {
            throw new DuplicateKeyException("E11000 duplicate key error collection: usuarios index: email");
        }

        @GetMapping("/teste/negado")
        void negado() {
            throw new AccessDeniedException("Access Denied");
        }

        @GetMapping("/teste/inexistente")
        void inexistente() {
            throw new NoSuchElementException("No value present");
        }
    }

    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ControllerFalso())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void duplicateKey_devolve400() throws Exception {
        mockMvc.perform(get("/teste/duplicado"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void noSuchElement_devolve404() throws Exception {
        mockMvc.perform(get("/teste/inexistente"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // Import corrigido: o handler agora trata a AccessDeniedException do Spring Security
    @Test
    void accessDenied_devolve403() throws Exception {
        mockMvc.perform(get("/teste/negado"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }
}
