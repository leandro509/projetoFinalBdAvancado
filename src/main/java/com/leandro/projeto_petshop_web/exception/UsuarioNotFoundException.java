package com.leandro.projeto_petshop_web.exception;

public class UsuarioNotFoundException extends Exception {
    public UsuarioNotFoundException() {
        super("Usuário não encontrado");
    }
}
