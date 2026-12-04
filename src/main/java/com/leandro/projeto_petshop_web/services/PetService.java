package com.leandro.projeto_petshop_web.services;

import com.leandro.projeto_petshop_web.database.model.AgendamentoEntity;
import com.leandro.projeto_petshop_web.database.model.PetEntity;
import com.leandro.projeto_petshop_web.database.model.UsuarioEntity;
import com.leandro.projeto_petshop_web.database.repository.PetRepository;
import com.leandro.projeto_petshop_web.database.repository.UsuarioRepository;
import com.leandro.projeto_petshop_web.dto.PetDto;
import com.leandro.projeto_petshop_web.exception.PetNotFoundException;
import com.leandro.projeto_petshop_web.exception.UsuarioNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


@Service
@RequiredArgsConstructor
public class PetService {

    private final UsuarioRepository usuarioRepository;
    private final PetRepository petRepository;

    public PetDto createPet(PetDto petDto) throws UsuarioNotFoundException {

        UsuarioEntity usuarioEntity = usuarioRepository.findById(petDto.getUsuarioId())
                .orElseThrow(() -> new UsuarioNotFoundException());

        PetEntity novoPet = PetEntity.builder()
                .usuario(usuarioEntity)
                .nome(petDto.getNome())
                .raca(petDto.getRaca())
                .tipo(petDto.getTipo())
                .sexo(petDto.getSexo())
                .build();

        petRepository.save(novoPet);

        petDto.setId(novoPet.getPetId());
        return petDto;
    }

    public PetDto updatePet(PetDto petDto, Long id) throws PetNotFoundException, UsuarioNotFoundException {
        if (petRepository.existsById(id) == true) {
            PetEntity petEntity = petRepository.getReferenceById(id);
            petEntity.setNome(petDto.getNome());
            petEntity.setRaca(petDto.getRaca());
            petEntity.setTipo(petDto.getTipo());
            petEntity.setSexo(petDto.getSexo());

            // Objects.equals compara o valor dos Long (o != comparava a referência do objeto)
            Long donoAtual = petEntity.getUsuario() != null ? petEntity.getUsuario().getUsuarioId() : null;
            if (petDto.getUsuarioId() != null && !Objects.equals(petDto.getUsuarioId(), donoAtual)) {
                UsuarioEntity novoDono = usuarioRepository.findById(petDto.getUsuarioId())
                        .orElseThrow(() -> new UsuarioNotFoundException());
                petEntity.setUsuario(novoDono);
            }

            petRepository.save(petEntity);
        } else {
            throw new PetNotFoundException();
        }
        petDto.setId(id);
        return petDto;
    }

    public PetDto findPetById(Long id) throws PetNotFoundException {
        PetEntity pet = petRepository.findById(id).orElseThrow(() -> new PetNotFoundException());
        return toDto(pet);
    }

    public List<PetDto> findAllPets() {
        List<PetDto> petDtos = new ArrayList<>();
        for (PetEntity petEntity : petRepository.findAll()) {
            petDtos.add(toDto(petEntity));
        }
        return petDtos;
    }

    public void deletePet(Long id) throws PetNotFoundException {
        if (petRepository.existsById(id) == true) {
            petRepository.deleteById(id);
        } else {
            throw new PetNotFoundException();
        }
    }

    private PetDto toDto(PetEntity petEntity) {
        PetDto petAchado = new PetDto();
        petAchado.setId(petEntity.getPetId());
        petAchado.setTipo(petEntity.getTipo());
        petAchado.setSexo(petEntity.getSexo());
        petAchado.setRaca(petEntity.getRaca());
        petAchado.setNome(petEntity.getNome());

        if (petEntity.getUsuario() != null) {
            petAchado.setUsuarioId(petEntity.getUsuario().getUsuarioId());
        }

        List<Long> agendamentosPet = new ArrayList<>();
        if (petEntity.getAgendamentos() != null) {
            for (AgendamentoEntity agendamento : petEntity.getAgendamentos()) {
                agendamentosPet.add(agendamento.getId());
            }
        }
        petAchado.setAgendamentosIds(agendamentosPet);
        return petAchado;
    }
}
