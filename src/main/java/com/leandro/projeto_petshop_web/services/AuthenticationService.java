package com.leandro.projeto_petshop_web.services;

import com.leandro.projeto_petshop_web.config.TokenProvider;
import com.leandro.projeto_petshop_web.database.model.RolesEntity;
import com.leandro.projeto_petshop_web.database.model.UsuarioEntity;
import com.leandro.projeto_petshop_web.database.repository.RolesRepository;
import com.leandro.projeto_petshop_web.database.repository.UsuarioRepository;
import com.leandro.projeto_petshop_web.dto.LoginRequestDto;
import com.leandro.projeto_petshop_web.dto.TokenResponseDto;
import com.leandro.projeto_petshop_web.dto.UsuarioDto;
import com.leandro.projeto_petshop_web.enums.Roles;
import com.leandro.projeto_petshop_web.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final RolesRepository rolesRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final TokenProvider tokenProvider;

    // Lê a propriedade do application.yaml, que já tem valor padrão (15 minutos)
    @Value("${jwt.expiration}")
    private long expirationTime;

    public UsuarioDto registrarUsuario(UsuarioDto usuarioDto) throws BadRequestException {
        UsuarioEntity novoUsuario = usuarioRepository.findByEmail(usuarioDto.getEmail())
                .orElse(null);

        if (novoUsuario != null) {
            throw new BadRequestException("Usuário já cadastrado com esse email");
        }

        RolesEntity role = rolesRepository.findByNome(Roles.ROLE_USER.name())
                .orElseGet(() -> rolesRepository.save(RolesEntity.builder()
                        .nome((Roles.ROLE_USER.name()))
                        .build()));

        UsuarioEntity usuarioSalvo = UsuarioEntity.builder()
                .nome(usuarioDto.getNome())
                .email(usuarioDto.getEmail())
                .roles(Set.of(role))
                .senha(passwordEncoder.encode(usuarioDto.getSenha()))
                .numeroTelefone(usuarioDto.getNumeroTelefone())
                .build();
        usuarioRepository.save(usuarioSalvo);

        usuarioDto.setId(usuarioSalvo.getUsuarioId());
        usuarioDto.setRoles(Set.of(role.getAuthority()));
        return usuarioDto;
    }

    public TokenResponseDto login(LoginRequestDto loginRequestDto) throws Exception {
        try {
            Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequestDto.getEmail(), loginRequestDto.getSenha()));

            //authentication provider -> userdetailsservice -> passwordEncoder.matches() -> autenticado, passo a passo do que o authentication manager faz

            String token = tokenProvider.gerarToken(authentication);

            return new TokenResponseDto(token, expirationTime);

        }catch(BadCredentialsException e) {
            throw new BadRequestException("Credenciais inválidas");
        }catch(Exception e){
            throw e;
        }


    }

}
