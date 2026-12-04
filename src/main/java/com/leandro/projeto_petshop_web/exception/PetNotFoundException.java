package com.leandro.projeto_petshop_web.exception;

public class PetNotFoundException extends Exception {
    public PetNotFoundException() {
        super("Pet não encontrado");
    }
}
