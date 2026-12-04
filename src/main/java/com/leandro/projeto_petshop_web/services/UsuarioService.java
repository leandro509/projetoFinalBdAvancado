package com.leandro.projeto_petshop_web.services;

import com.leandro.projeto_petshop_web.database.model.PetEntity;
import com.leandro.projeto_petshop_web.database.model.UsuarioEntity;
import com.leandro.projeto_petshop_web.database.repository.UsuarioRepository;
import com.leandro.projeto_petshop_web.dto.UsuarioDto;
import com.leandro.projeto_petshop_web.exception.BadRequestException;
import com.leandro.projeto_petshop_web.exception.UsuarioNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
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
    private final PasswordEncoder passwordEncoder;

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
            // Criptografa como no cadastro; antes a senha era gravada em texto puro e o login quebrava
            usuarioEntity.setSenha(passwordEncoder.encode(usuarioDto.getSenha()));
            usuarioEntity.setNumeroTelefone(usuarioDto.getNumeroTelefone());
            usuarioRepository.save(usuarioEntity);

            usuarioDto.setId(id);
            return usuarioDto;
        } else {
            throw new UsuarioNotFoundException();
        }
    }

    public UsuarioDto findUsuarioById(Long id) throws UsuarioNotFoundException {
        UsuarioEntity usuarioEntity = usuarioRepository.findById(id).orElseThrow(() -> new UsuarioNotFoundException());
        return toDto(usuarioEntity);
    }

    public List<UsuarioDto> findAllUsuarios() {
        List<UsuarioDto> usuarioDtos = new ArrayList<>();
        for (UsuarioEntity usuarioEntity : usuarioRepository.findAll()) {
            usuarioDtos.add(toDto(usuarioEntity));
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

    // A senha (mesmo criptografada) nunca entra na resposta
    private UsuarioDto toDto(UsuarioEntity usuarioEntity) {
        UsuarioDto usuarioDto = new UsuarioDto();
        usuarioDto.setId(usuarioEntity.getUsuarioId());
        Set<String> roles = usuarioEntity.getRoles() == null ? Set.of() : usuarioEntity.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
        usuarioDto.setRoles(roles);
        usuarioDto.setNome(usuarioEntity.getNome());
        usuarioDto.setEmail(usuarioEntity.getEmail());
        usuarioDto.setNumeroTelefone(usuarioEntity.getNumeroTelefone());

        List<Long> petIds = new ArrayList<>();
        if (usuarioEntity.getPets() != null) {
            for (PetEntity petsUsuario : usuarioEntity.getPets()) {
                petIds.add(petsUsuario.getPetId());
            }
        }
        usuarioDto.setPetIds(petIds);
        return usuarioDto;
    }
}
