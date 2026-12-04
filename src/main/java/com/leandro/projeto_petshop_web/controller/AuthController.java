package com.leandro.projeto_petshop_web.controller;

import com.leandro.projeto_petshop_web.dto.LoginRequestDto;
import com.leandro.projeto_petshop_web.dto.TokenResponseDto;
import com.leandro.projeto_petshop_web.dto.UsuarioDto;
import com.leandro.projeto_petshop_web.exception.BadRequestException;
import com.leandro.projeto_petshop_web.services.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Gerencia o login e o registro de novos usuários, todos os usuários podem acessar.")
public class AuthController {

    private final AuthenticationService authenticationService;

    @Operation(summary = "Registra usuário", description = "Procura na base de dados se existe um usuário cadastrado com esse email, se não houver o novo usuário é salvo no banco de dados e se houver é retornado uma exceção.")
    @PostMapping("/register")
    public UsuarioDto register(@Valid @RequestBody UsuarioDto usuarioDto) throws BadRequestException {
        return  authenticationService.registrarUsuario(usuarioDto);
    }

    @Operation(summary = "Login usuário", description = "Recebe um email e uma senha após isso o email e a senha são validados e se estiver tudo certo é retornado um token.")
    @PostMapping("/login")
    public TokenResponseDto login(@Valid @RequestBody LoginRequestDto loginRequestDto) throws Exception {
        return authenticationService.login(loginRequestDto);
    }

}
