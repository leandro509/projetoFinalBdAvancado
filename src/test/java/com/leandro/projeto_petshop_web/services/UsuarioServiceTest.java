package com.leandro.projeto_petshop_web.services;

import com.leandro.projeto_petshop_web.database.model.UsuarioEntity;
import com.leandro.projeto_petshop_web.database.repository.UsuarioRepository;
import com.leandro.projeto_petshop_web.dto.UsuarioDto;
import com.leandro.projeto_petshop_web.exception.BadRequestException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Correção 3: trocar o email para um que já é de outro usuário devolve erro 400. */
@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    private UsuarioDto dto(String email) {
        return UsuarioDto.builder()
                .nome("Leandro")
                .email(email)
                .senha("123456")
                .numeroTelefone("11999999999")
                .build();
    }

    @Test
    void updateUsuario_emailDeOutroUsuario_lancaBadRequest() {
        UsuarioEntity outroUsuario = UsuarioEntity.builder().usuarioId(2L).email("maria@email.com").build();
        when(usuarioRepository.existsById(1L)).thenReturn(true);
        when(usuarioRepository.findByEmail("maria@email.com")).thenReturn(Optional.of(outroUsuario));

        BadRequestException erro = assertThrows(BadRequestException.class,
                () -> usuarioService.updateUsuario(dto("maria@email.com"), 1L));

        assertEquals("Já existe usuário cadastrado com esse email", erro.getMessage());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void updateUsuario_mantendoOProprioEmail_salva() throws Exception {
        UsuarioEntity usuario = UsuarioEntity.builder().usuarioId(1L).email("leandro@email.com").build();
        when(usuarioRepository.existsById(1L)).thenReturn(true);
        when(usuarioRepository.findByEmail("leandro@email.com")).thenReturn(Optional.of(usuario));
        when(usuarioRepository.getReferenceById(1L)).thenReturn(usuario);
        when(passwordEncoder.encode("123456")).thenReturn("hash-bcrypt");

        usuarioService.updateUsuario(dto("leandro@email.com"), 1L);

        verify(usuarioRepository).save(usuario);
        // Item 2: a senha é gravada criptografada, não em texto puro
        assertEquals("hash-bcrypt", usuario.getSenha());
    }

    @Test
    void updateUsuario_emailNovoLivre_salva() throws Exception {
        UsuarioEntity usuario = UsuarioEntity.builder().usuarioId(1L).email("leandro@email.com").build();
        when(usuarioRepository.existsById(1L)).thenReturn(true);
        when(usuarioRepository.findByEmail("novo@email.com")).thenReturn(Optional.empty());
        when(usuarioRepository.getReferenceById(1L)).thenReturn(usuario);
        when(passwordEncoder.encode("123456")).thenReturn("hash-bcrypt");

        usuarioService.updateUsuario(dto("novo@email.com"), 1L);

        assertEquals("novo@email.com", usuario.getEmail());
        verify(usuarioRepository).save(usuario);
    }

    // Itens 3 e 8: a busca devolve o id e nunca a senha
    @Test
    void findUsuarioById_devolveIdESemSenha() throws Exception {
        UsuarioEntity usuario = UsuarioEntity.builder()
                .usuarioId(1L).nome("Leandro").email("leandro@email.com").senha("hash-bcrypt").build();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        UsuarioDto encontrado = usuarioService.findUsuarioById(1L);

        assertEquals(1L, encontrado.getId());
        assertNull(encontrado.getSenha());
    }

    // Item 11: sem usuários a listagem devolve lista vazia (antes lançava 404)
    @Test
    void findAllUsuarios_semUsuarios_devolveListaVazia() {
        when(usuarioRepository.findAll()).thenReturn(List.of());

        assertTrue(usuarioService.findAllUsuarios().isEmpty());
    }
}
