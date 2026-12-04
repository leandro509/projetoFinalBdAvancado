package com.leandro.projeto_petshop_web;

import com.leandro.projeto_petshop_web.controller.AgendamentoController;
import com.leandro.projeto_petshop_web.controller.PetController;
import com.leandro.projeto_petshop_web.controller.ServicoController;
import com.leandro.projeto_petshop_web.controller.UsuarioController;
import jakarta.validation.Valid;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Correção 2: todo POST/PUT que recebe um corpo (@RequestBody) com DTO
 * precisa validar esse corpo com @Valid. Sem isso, um PUT com "nome": null
 * é gravado no MongoDB, que não tem as restrições NOT NULL do Postgres.
 */
class ControllersValidacaoTest {

    @Test
    void postsEPutsValidamOCorpoDaRequisicao() {
        Class<?>[] controllers = {
                PetController.class, ServicoController.class,
                UsuarioController.class, AgendamentoController.class
        };

        for (Class<?> controller : controllers) {
            for (Method metodo : controller.getDeclaredMethods()) {
                boolean escrita = metodo.isAnnotationPresent(PutMapping.class)
                        || metodo.isAnnotationPresent(PostMapping.class);
                if (!escrita) {
                    continue;
                }
                for (Parameter parametro : metodo.getParameters()) {
                    boolean corpoComDto = parametro.isAnnotationPresent(RequestBody.class)
                            && parametro.getType().getPackageName().endsWith(".dto");
                    if (corpoComDto) {
                        assertTrue(parametro.isAnnotationPresent(Valid.class),
                                controller.getSimpleName() + "." + metodo.getName()
                                        + ": o @RequestBody precisa de @Valid");
                    }
                }
            }
        }
    }
}
