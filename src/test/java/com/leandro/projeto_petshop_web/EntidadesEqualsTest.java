package com.leandro.projeto_petshop_web;

import com.leandro.projeto_petshop_web.database.model.AgendamentoEntity;
import com.leandro.projeto_petshop_web.database.model.RolesEntity;
import com.leandro.projeto_petshop_web.database.model.ServicoEntity;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Correção 1: entidades com o mesmo id são iguais; sem id, cada objeto é único. */
class EntidadesEqualsTest {

    @Test
    void servico_mesmoId_ehIgual() {
        ServicoEntity a = ServicoEntity.builder().servicoId(1L).nomeServico("Banho").build();
        ServicoEntity b = ServicoEntity.builder().servicoId(1L).nomeServico("Banho").build();
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        Set<ServicoEntity> servicos = new HashSet<>(Set.of(a));
        servicos.add(b);
        assertEquals(1, servicos.size());
    }

    @Test
    void servico_idsDiferentesOuNulos_naoSaoIguais() {
        assertNotEquals(ServicoEntity.builder().servicoId(1L).build(), ServicoEntity.builder().servicoId(2L).build());
        assertNotEquals(ServicoEntity.builder().build(), ServicoEntity.builder().build());
    }

    @Test
    void role_mesmoId_ehIgual() {
        RolesEntity a = RolesEntity.builder().id(1).nome("ROLE_USER").build();
        RolesEntity b = RolesEntity.builder().id(1).nome("ROLE_USER").build();
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(RolesEntity.builder().build(), RolesEntity.builder().build());
    }

    // Item 13: agendamentos são comparados pelo id, com hashCode coerente e sem erro com null
    @Test
    void agendamento_comparadoPeloId() {
        java.time.LocalDateTime mesmaData = java.time.LocalDateTime.of(2026, 12, 10, 14, 0);
        AgendamentoEntity a = AgendamentoEntity.builder().id(1L).data(mesmaData).build();
        AgendamentoEntity b = AgendamentoEntity.builder().id(1L).data(mesmaData).build();
        AgendamentoEntity outroPetMesmaData = AgendamentoEntity.builder().id(2L).data(mesmaData).build();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, outroPetMesmaData);
        assertFalse(a.equals(null));
        assertFalse(a.equals("texto"));
    }
}
