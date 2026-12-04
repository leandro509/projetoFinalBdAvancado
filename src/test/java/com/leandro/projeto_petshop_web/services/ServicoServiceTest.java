package com.leandro.projeto_petshop_web.services;

import com.leandro.projeto_petshop_web.database.model.ServicoEntity;
import com.leandro.projeto_petshop_web.database.repository.ServicoRepository;
import com.leandro.projeto_petshop_web.dto.ServicoDto;
import com.leandro.projeto_petshop_web.exception.BadRequestException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServicoServiceTest {

    @Mock
    private ServicoRepository servicoRepository;

    @InjectMocks
    private ServicoService servicoService;

    // Item 5: serviço novo é criado e a resposta traz o id gerado
    @Test
    void createServico_nomeNovo_salvaEDevolveId() throws Exception {
        when(servicoRepository.findByNomeServico("Banho")).thenReturn(Optional.empty());
        // Simula o SequenceIdListener, que preenche o id ao salvar
        when(servicoRepository.save(any(ServicoEntity.class))).thenAnswer(invocacao -> {
            ServicoEntity servico = invocacao.getArgument(0);
            servico.setServicoId(7L);
            return servico;
        });

        ServicoDto criado = servicoService.createServico(ServicoDto.builder().nomeServico("Banho").preco(50.0).build());

        assertEquals(7L, criado.getId());
    }

    // Item 5: nome repetido não cria um segundo serviço
    @Test
    void createServico_nomeJaExistente_lancaBadRequest() {
        when(servicoRepository.findByNomeServico("Banho"))
                .thenReturn(Optional.of(ServicoEntity.builder().servicoId(1L).nomeServico("Banho").build()));

        assertThrows(BadRequestException.class,
                () -> servicoService.createServico(ServicoDto.builder().nomeServico("Banho").preco(50.0).build()));
        verify(servicoRepository, never()).save(any());
    }

    // Item 11: sem serviços a listagem devolve lista vazia (antes lançava 404)
    @Test
    void findAllServicos_semServicos_devolveListaVazia() {
        when(servicoRepository.findAll()).thenReturn(List.of());

        assertTrue(servicoService.findAllServicos().isEmpty());
    }
}
