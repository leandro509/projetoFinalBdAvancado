package com.leandro.projeto_petshop_web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class ProjetoPetshopWebApplication {

    // O MongoDB guarda datas em UTC e o Java converte LocalDateTime usando o fuso da máquina.
    // Fixar o fuso evita que os horários dos agendamentos mudem se o servidor estiver em outro fuso.
    public static final String FUSO_HORARIO = "America/Sao_Paulo";

	public static void main(String[] args) {
        configurarFusoHorario();
        SpringApplication.run(ProjetoPetshopWebApplication.class, args);
	}

    static void configurarFusoHorario() {
        TimeZone.setDefault(TimeZone.getTimeZone(FUSO_HORARIO));
    }

}
