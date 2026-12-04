package com.leandro.projeto_petshop_web.services;

import com.leandro.projeto_petshop_web.database.model.AgendamentoEntity;
import com.leandro.projeto_petshop_web.database.model.PetEntity;
import com.leandro.projeto_petshop_web.database.model.UsuarioEntity;
import com.leandro.projeto_petshop_web.database.repository.PetRepository;
import com.leandro.projeto_petshop_web.database.repository.UsuarioRepository;
import com.leandro.projeto_petshop_web.dto.PetDto;
import com.leandro.projeto_petshop_web.enums.SexoPet;
import com.leandro.projeto_petshop_web.enums.TipoPet;
import com.leandro.projeto_petshop_web.exception.UsuarioNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PetServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PetRepository petRepository;

    @InjectMocks
    private PetService petService;

    private PetDto dto(Long usuarioId) {
        return PetDto.builder().usuarioId(usuarioId).nome("Rex").raca("Labrador")
                .tipo(TipoPet.CACHORRO).sexo(SexoPet.MACHO).build();
    }

    private PetEntity petDoUsuario(Long petId, Long usuarioId) {
        return PetEntity.builder().petId(petId).nome("Rex")
                .usuario(UsuarioEntity.builder().usuarioId(usuarioId).build()).build();
    }

    // Item 9: mesmo dono com ids acima de 127 (onde != falhava) não troca o dono
    @Test
    void updatePet_mesmoDono_naoBuscaOutroUsuario() throws Exception {
        PetEntity pet = petDoUsuario(1L, 1000L);
        when(petRepository.existsById(1L)).thenReturn(true);
        when(petRepository.getReferenceById(1L)).thenReturn(pet);

        petService.updatePet(dto(Long.valueOf(1000L)), 1L);

        verify(usuarioRepository, never()).findById(anyLong());
    }

    // Item 9: novo dono inexistente devolve UsuarioNotFoundException (antes: NoSuchElementException/500)
    @Test
    void updatePet_novoDonoInexistente_lancaUsuarioNotFound() {
        PetEntity pet = petDoUsuario(1L, 1L);
        when(petRepository.existsById(1L)).thenReturn(true);
        when(petRepository.getReferenceById(1L)).thenReturn(pet);
        when(usuarioRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(UsuarioNotFoundException.class, () -> petService.updatePet(dto(2L), 1L));
    }

    // Itens 8 e 14: a busca devolve o id do pet e a lista de agendamentos (antes era calculada e descartada)
    @Test
    void findPetById_devolveIdEAgendamentos() throws Exception {
        PetEntity pet = petDoUsuario(3L, 1L);
        pet.setAgendamentos(Set.of(AgendamentoEntity.builder().id(10L).build()));
        when(petRepository.findById(3L)).thenReturn(Optional.of(pet));

        PetDto encontrado = petService.findPetById(3L);

        assertEquals(3L, encontrado.getId());
        assertEquals(List.of(10L), encontrado.getAgendamentosIds());
    }

    // Item 11: sem pets a listagem devolve lista vazia (antes lançava 404)
    @Test
    void findAllPets_semPets_devolveListaVazia() {
        when(petRepository.findAll()).thenReturn(List.of());

        assertTrue(petService.findAllPets().isEmpty());
    }
}
