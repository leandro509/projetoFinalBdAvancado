package com.leandro.projeto_petshop_web.exception;

public class ServicoNotFoundException extends Exception {
    public ServicoNotFoundException() {
        super("Serviço não encontrado");
    }
}
