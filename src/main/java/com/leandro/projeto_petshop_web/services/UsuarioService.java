package com.leandro.projeto_petshop_web.services;

import com.leandro.projeto_petshop_web.database.model.PetEntity;
import com.leandro.projeto_petshop_web.database.model.UsuarioEntity;
import com.leandro.projeto_petshop_web.database.repository.ServicoRepository;
import com.leandro.projeto_petshop_web.database.repository.UsuarioRepository;
import com.leandro.projeto_petshop_web.dto.UsuarioDto;
import com.leandro.projeto_petshop_web.exception.BadRequestException;
import com.leandro.projeto_petshop_web.exception.UsuarioNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    /*
    public UsuarioDto createUsuario(UsuarioDto usuarioDto) {
        UsuarioEntity novoUsuario = UsuarioEntity.builder()
                .nome(usuarioDto.getNome())
                .email(usuarioDto.getEmail())
                .senha(usuarioDto.getSenha())
                .numeroTelefone(usuarioDto.getNumeroTelefone())
                .build();
        usuarioRepository.save(novoUsuario);
        return usuarioDto;
    }

     */

    public UsuarioDto updateUsuario(UsuarioDto usuarioDto, Long id) throws UsuarioNotFoundException, BadRequestException {
        if (usuarioRepository.existsById(id) == true) {
            // O email é único: não deixa trocar para um email que já pertence a outro usuário
            Optional<UsuarioEntity> donoDoEmail = usuarioRepository.findByEmail(usuarioDto.getEmail());
            if (donoDoEmail.isPresent() && !donoDoEmail.get().getUsuarioId().equals(id)) {
                throw new BadRequestException("Já existe usuário cadastrado com esse email");
            }

            UsuarioEntity usuarioEntity = usuarioRepository.getReferenceById(id);
            usuarioEntity.setNome(usuarioDto.getNome());
            usuarioEntity.setEmail(usuarioDto.getEmail());
            usuarioEntity.setSenha(usuarioDto.getSenha());
            usuarioEntity.setNumeroTelefone(usuarioDto.getNumeroTelefone());
            usuarioRepository.save(usuarioEntity);
            return usuarioDto;
        } else {
            throw new UsuarioNotFoundException();
        }
    }

    public UsuarioDto findUsuarioById(Long id) throws UsuarioNotFoundException {
        UsuarioEntity usuarioEntity = usuarioRepository.findById(id).orElseThrow(() -> new UsuarioNotFoundException());
        UsuarioDto usuarioDto = new UsuarioDto();
        Set<String> roles = usuarioEntity.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .collect(Collectors.toSet());
        usuarioDto.setRoles(roles);
        usuarioDto.setNome(usuarioEntity.getNome());
        usuarioDto.setEmail(usuarioEntity.getEmail());
        usuarioDto.setSenha(usuarioEntity.getSenha());
        usuarioDto.setNumeroTelefone(usuarioEntity.getNumeroTelefone());
        return usuarioDto;
    }

    public List<UsuarioDto> findAllUsuarios() throws UsuarioNotFoundException {

        if(usuarioRepository.findAll().isEmpty()) {
            throw new UsuarioNotFoundException();
        }

        List<UsuarioDto> usuarioDtos = new ArrayList<>();
        for (UsuarioEntity usuarioEntity : usuarioRepository.findAll()) {
            UsuarioDto usuarioDto = new UsuarioDto();
            Set<String> roles = usuarioEntity.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toSet());
            usuarioDto.setRoles(roles);
            usuarioDto.setNome(usuarioEntity.getNome());
            usuarioDto.setEmail(usuarioEntity.getEmail());
            usuarioDto.setSenha(usuarioEntity.getSenha());
            usuarioDto.setNumeroTelefone(usuarioEntity.getNumeroTelefone());

            if (usuarioEntity.getPets() != null) {
                List<Long> petIds = new ArrayList<>();
                for (PetEntity petsUsuario : usuarioEntity.getPets()) {
                    petIds.add(petsUsuario.getPetId());
                }
                usuarioDto.setPetIds(petIds);
            }
            usuarioDtos.add(usuarioDto);
        }
        return usuarioDtos;
    }

    public void deleteUsuario(Long id) throws UsuarioNotFoundException {
        if (usuarioRepository.existsById(id) == true) {
            usuarioRepository.deleteById(id);
        } else {
            throw new UsuarioNotFoundException();
        }
    }
}
