package com.leandro.projeto_petshop_web.services;

import com.leandro.projeto_petshop_web.database.model.AgendamentoEntity;
import com.leandro.projeto_petshop_web.database.model.PetEntity;
import com.leandro.projeto_petshop_web.database.model.ServicoEntity;
import com.leandro.projeto_petshop_web.database.repository.AgendamentoRepository;
import com.leandro.projeto_petshop_web.database.repository.PetRepository;
import com.leandro.projeto_petshop_web.database.repository.ServicoRepository;
import com.leandro.projeto_petshop_web.dto.AgendamentoDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes de unidade: não precisam de MongoDB rodando.
 * Os repositórios são simulados com Mockito e, como no MongoDB real,
 * cada findById devolve uma instância NOVA do objeto.
 */
@ExtendWith(MockitoExtension.class)
class AgendamentoServiceTest {

    @Mock
    private AgendamentoRepository agendamentoRepository;
    @Mock
    private PetRepository petRepository;
    @Mock
    private ServicoRepository servicoRepository;

    @InjectMocks
    private AgendamentoService agendamentoService;

    @BeforeEach
    void configurarServicos() {
        // Simula o MongoDB: cada busca cria um objeto novo com o mesmo id
        when(servicoRepository.findById(anyLong())).thenAnswer(invocacao -> {
            Long id = invocacao.getArgument(0);
            return Optional.of(ServicoEntity.builder()
                    .servicoId(id)
                    .nomeServico("Servico " + id)
                    .preco(50.0)
                    .build());
        });
    }

    // Correção 1: adicionar o mesmo serviço duas vezes não pode duplicá-lo
    @Test
    void addServico_mesmoServicoDuasVezes_naoDuplica() throws Exception {
        AgendamentoEntity agendamento = AgendamentoEntity.builder()
                .id(1L)
                .data(LocalDateTime.of(2026, 12, 10, 14, 0))
                .servicos(new HashSet<>())
                .build();
        when(agendamentoRepository.findById(1L)).thenReturn(Optional.of(agendamento));

        agendamentoService.addServico(1L, 2L);
        agendamentoService.addServico(1L, 2L);

        assertEquals(1, agendamento.getServicos().size());
    }

    // Correção 1: lista de ids repetidos também não pode duplicar
    @Test
    void addServicos_idsRepetidos_naoDuplica() throws Exception {
        AgendamentoEntity agendamento = AgendamentoEntity.builder()
                .id(1L)
                .data(LocalDateTime.of(2026, 12, 10, 14, 0))
                .servicos(new HashSet<>())
                .build();
        when(agendamentoRepository.findById(1L)).thenReturn(Optional.of(agendamento));

        agendamentoService.addServicos(1L, List.of(1L, 1L, 2L));
        agendamentoService.addServicos(1L, List.of(2L));

        assertEquals(2, agendamento.getServicos().size());
    }

    // Correção 1: criar agendamento com servicoIds [1, 1] grava o serviço uma vez só
    @Test
    void createAgendamento_servicoIdsRepetidos_gravaSemDuplicar() throws Exception {
        LocalDateTime data = LocalDateTime.of(2026, 12, 10, 14, 0);
        when(petRepository.findById(1L)).thenReturn(Optional.of(PetEntity.builder().petId(1L).build()));
        when(agendamentoRepository.findByDataAndPetPetId(data, 1L)).thenReturn(List.of());

        agendamentoService.createAgendamento(AgendamentoDto.builder()
                .data(data)
                .petId(1L)
                .servicoIds(List.of(1L, 1L))
                .build());

        ArgumentCaptor<AgendamentoEntity> salvo = ArgumentCaptor.forClass(AgendamentoEntity.class);
        verify(agendamentoRepository).save(salvo.capture());
        assertEquals(1, salvo.getValue().getServicos().size());
    }

    // Correção 4: data com nanossegundos é normalizada para milissegundos (precisão do MongoDB)
    @Test
    void createAgendamento_dataComNanossegundos_normalizaParaMilissegundos() throws Exception {
        LocalDateTime dataComNanos = LocalDateTime.of(2026, 12, 10, 14, 0, 0, 123_456_789);
        LocalDateTime dataEmMillis = LocalDateTime.of(2026, 12, 10, 14, 0, 0, 123_000_000);
        when(petRepository.findById(1L)).thenReturn(Optional.of(PetEntity.builder().petId(1L).build()));
        when(agendamentoRepository.findByDataAndPetPetId(dataEmMillis, 1L)).thenReturn(List.of());

        agendamentoService.createAgendamento(AgendamentoDto.builder()
                .data(dataComNanos)
                .petId(1L)
                .servicoIds(List.of(1L))
                .build());

        ArgumentCaptor<AgendamentoEntity> salvo = ArgumentCaptor.forClass(AgendamentoEntity.class);
        verify(agendamentoRepository).save(salvo.capture());
        assertEquals(dataEmMillis, salvo.getValue().getData());
    }
}
