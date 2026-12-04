package com.leandro.projeto_petshop_web;

import org.junit.jupiter.api.Test;

import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Correção 4: a aplicação fixa o fuso horário, independente do fuso da máquina. */
class FusoHorarioTest {

    @Test
    void configurarFusoHorario_defineAmericaSaoPaulo() {
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            ProjetoPetshopWebApplication.configurarFusoHorario();

            assertEquals("America/Sao_Paulo", TimeZone.getDefault().getID());
        } finally {
            TimeZone.setDefault(original);
        }
    }
}
