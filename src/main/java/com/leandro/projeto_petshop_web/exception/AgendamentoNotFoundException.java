package com.leandro.projeto_petshop_web.exception;

public class AgendamentoNotFoundException extends Exception {
    public AgendamentoNotFoundException() {
        super("Agendamento não encontrado");
    }
}
