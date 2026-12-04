package com.leandro.projeto_petshop_web.controller;

import com.leandro.projeto_petshop_web.dto.ServicoDto;
import com.leandro.projeto_petshop_web.exception.BadRequestException;
import com.leandro.projeto_petshop_web.exception.NotFoundException;
import com.leandro.projeto_petshop_web.exception.ServicoNotFoundException;
import com.leandro.projeto_petshop_web.services.ServicoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/servicos")
@Tag(name = "Serviços", description = "Gerencia os serviços que cada agendamento pode ter, somente ADMINS podem buscar e alterar os serviços.")
public class ServicoController {
    private final ServicoService servicoService;

    @Operation(summary = "Procura todos os Serviços", description = "Procura na base de dados todos os serviços que já foram cadastrados.")
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<ServicoDto> findAllServicos() throws ServicoNotFoundException {
        return servicoService.findAllServicos();
    }

    @Operation(summary = "Procura serviço por ID", description = "Procura na base de dados se existe um serviço cadastrado com esse Id, se não houver retorna uma exceção")
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ServicoDto findById(@PathVariable Long id) throws NotFoundException {
        return servicoService.findServicoById(id);
    }

    @Operation(summary = "Cria serviço", description = "Procura na base de dados se existe um serviço cadastrado com esse nome, se houver retorna uma exceção e se não houver adiciona o serviço no banco de dados.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServicoDto createServico(@Valid @RequestBody ServicoDto servico) throws BadRequestException {
        return servicoService.createServico(servico);
    }

    @Operation(summary = "Atualiza serviço por ID", description = "Procura na base de dados se existe um serviço cadastrado com esse Id, se não houver retorna uma exceção e se houver atualiza o serviço com os novos dados.")
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ServicoDto updateServico(@PathVariable Long id,
                                    @Valid @RequestBody ServicoDto servico) throws ServicoNotFoundException {

        return servicoService.updateServico(servico, id);
    }

    @Operation(summary = "Deleta serviço por ID", description = "Procura na base de dados se existe um serviço cadastrado com esse Id, se não houver retorna uma exceção e se houver deleta o serviço do banco de dados.")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteServico(@PathVariable Long id) throws ServicoNotFoundException {
        servicoService.deleteServico(id);
    }

}
