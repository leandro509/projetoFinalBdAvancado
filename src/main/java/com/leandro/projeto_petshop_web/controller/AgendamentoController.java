
package com.leandro.projeto_petshop_web.controller;


import com.leandro.projeto_petshop_web.dto.AgendamentoDto;
import com.leandro.projeto_petshop_web.exception.*;
import com.leandro.projeto_petshop_web.services.AgendamentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


import java.util.List;


//Sem regras de negócio aqui
//Todas as rotas ficam aqui dentro de controllers
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/agendamento")
@Tag(name = "Agendamentos", description = "Gerencia os agendamentos que cada pet tem, somente ADMINS podem buscar e alterar os agendamentos.")
public class AgendamentoController {

    private final AgendamentoService agendamentoService;

    @Operation(summary = "Procura todos os agendamentos", description = "Procura na base de dados todos os agendamentos que existem.")
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<AgendamentoDto> findAllAgendamentos(){
        return agendamentoService.findAllAgendamentos();
    }

    @Operation(summary = "Procura agendamento por ID", description = "Procura na base de dados se existe um agendamento cadastrado com esse Id, se não houver retorna uma exceção e se houver retorna o agendamento.")
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public AgendamentoDto findAgendamentoById(@PathVariable Long id) throws AgendamentoNotFoundException {
        return agendamentoService.findAgendamentoById(id);
    }

    @Operation(summary = "Cria agendamento", description = "Procura na base de dados se já existe um agendamento cadastrado para esse pet na data passada, se houver retorna uma exceção e se não houver cria o agendamento.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgendamentoDto createAgendamento(@Valid @RequestBody AgendamentoDto agendamento) throws BadRequestException, ServicoNotFoundException, PetNotFoundException {
        return agendamentoService.createAgendamento(agendamento);
    }

    @Operation(summary = "Atualiza agedamento por ID", description = "Procura na base de dados se existe um agendamento cadastrado com esse Id, se não houver retorna uma exceção e se houver atualiza os dados do agendamento.")
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public AgendamentoDto updateAgendamento(@PathVariable Long id,
                                                @Valid @RequestBody AgendamentoDto agendamento) throws BadRequestException, ServicoNotFoundException, AgendamentoNotFoundException, PetNotFoundException {
        return agendamentoService.updateAgendamento(agendamento, id);
    }

    @Operation(summary = "Deleta agendamento por ID", description = "Procura na base de dados se existe um agendamento cadastrado com esse Id, se não houver retorna uma exceção e se houver deleta o agendamento do banco de dados.")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAgendamento(@PathVariable Long id) throws AgendamentoNotFoundException {
        agendamentoService.deleteAgendamento(id);
    }

    @Operation(summary = "Adiciona serviços ao agendamento", description = "Procura na base de dados se existe um agendamento cadastrado com esse Id, se não houver retorna uma exceção e se houver recebe uma lista de Ids de serviços que serão adicionados ao agendamento.")
    @PutMapping("/{agendamentoId}/servicos")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void adicionaServicos(@PathVariable Long agendamentoId, @RequestBody List<Long> servicosIds) throws ServicoNotFoundException, AgendamentoNotFoundException {
        agendamentoService.addServicos(agendamentoId, servicosIds);
    }

    @Operation(summary = "Adiciona serviço ao agendamento", description = "Procura na base de dados se existe um agendamento cadastrado com esse Id, se não houver retorna uma exceção e se houver recebe um Id serviço que vai ser adicionado ao agendamento.")
    @PutMapping("/{agendamentoId}/servicos/{servicoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void adicionaServico(@PathVariable Long agendamentoId, @PathVariable Long servicoId) throws ServicoNotFoundException, AgendamentoNotFoundException {
         agendamentoService.addServico(agendamentoId, servicoId);
    }

}
