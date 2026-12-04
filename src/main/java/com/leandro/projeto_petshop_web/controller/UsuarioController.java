
package com.leandro.projeto_petshop_web.controller;

import com.leandro.projeto_petshop_web.dto.UsuarioDto;
import com.leandro.projeto_petshop_web.exception.BadRequestException;
import com.leandro.projeto_petshop_web.exception.UsuarioNotFoundException;
import com.leandro.projeto_petshop_web.services.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@Validated
@RestController
@RequiredArgsConstructor //injeção de dependências
@RequestMapping("usuarios")
@Tag(name = "Usuarios", description = "Gerencia os usuários do sistema.")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @Operation(summary = "Procura todos os usuários", description = "Procura na base de dados todos os usuários que existem somente que tem role ADMIN pode chamar esse método.")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<UsuarioDto> findAllUsuarios() throws UsuarioNotFoundException {
        return usuarioService.findAllUsuarios();
    }

    @Operation(summary = "Procura usuário por ID", description = "Procura na base de dados se existe um usuário cadastrado com esse Id, se não houver retorna uma exceção e se houver o usuário é retornado. ADMINS conseguem buscar qualquer usuário e USERS só conseguem buscar o seu próprio cadastro.")
    @PreAuthorize("#id == authentication.principal.usuarioId or hasRole('ADMIN')")
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public UsuarioDto findUsuarioById(@PathVariable Long id) throws UsuarioNotFoundException {
        return usuarioService.findUsuarioById(id);
    }

    @Operation(summary = "Atualiza usuário por ID", description = "Procura na base de dados se existe um usuário cadastrado com esse Id, se não houver retorna uma exceção e se houver os dados do usuário são alterados. ADMINS conseguem atualizar os dados de qualquer usuário e USERS só conseguem atualizar o seu próprio cadastro.")
    @PreAuthorize("#id == authentication.principal.usuarioId or hasRole('ADMIN')")
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public UsuarioDto updateUsuario(@PathVariable Long id,
                               @Valid @RequestBody UsuarioDto usuario) throws UsuarioNotFoundException, BadRequestException {

        return usuarioService.updateUsuario(usuario, id);
    }

    @Operation(summary = "Deleta usuário por ID", description = "Procura na base de dados se existe um usuário cadastrado com esse Id, se não houver retorna uma exceção e se houver o usuário é deletado do sistema, somente ADMINS conseguem deletar usuários.")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUsuario(@PathVariable Long id) throws UsuarioNotFoundException {
        usuarioService.deleteUsuario(id);
    }

}
