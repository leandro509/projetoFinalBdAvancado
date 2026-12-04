package com.leandro.projeto_petshop_web;

import com.leandro.projeto_petshop_web.config.SecurityConfiguration;
import com.leandro.projeto_petshop_web.controller.UsuarioController;
import com.leandro.projeto_petshop_web.database.model.UsuarioEntity;
import com.leandro.projeto_petshop_web.services.AuthenticationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

/** Itens 1 e 10: configuração de segurança conferida sem subir a aplicação. */
class SegurancaTest {

    // Item 1: sem @EnableMethodSecurity os @PreAuthorize são ignorados
    @Test
    void methodSecurityAtivado() {
        assertTrue(SecurityConfiguration.class.isAnnotationPresent(EnableMethodSecurity.class));
    }

    // Item 1: as regras usam um campo que existe no UsuarioEntity (usuarioId, e não id)
    @Test
    void preAuthorizeUsaCampoExistenteDoUsuario() throws Exception {
        assertNotNull(UsuarioEntity.class.getMethod("getUsuarioId"));

        for (Method metodo : UsuarioController.class.getDeclaredMethods()) {
            PreAuthorize regra = metodo.getAnnotation(PreAuthorize.class);
            if (regra != null && regra.value().contains("principal.")) {
                assertTrue(regra.value().contains("principal.usuarioId"),
                        metodo.getName() + ": use authentication.principal.usuarioId");
            }
        }
    }

    // Item 10: a expiração vem da propriedade jwt.expiration, que tem valor padrão
    @Test
    void expiracaoDoTokenLidaDaPropriedade() throws Exception {
        Value valor = AuthenticationService.class.getDeclaredField("expirationTime").getAnnotation(Value.class);
        assertEquals("${jwt.expiration}", valor.value());
    }
}
