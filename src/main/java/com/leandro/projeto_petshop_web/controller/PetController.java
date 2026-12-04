package com.leandro.projeto_petshop_web.controller;

import com.leandro.projeto_petshop_web.dto.PetDto;
import com.leandro.projeto_petshop_web.exception.NotFoundException;
import com.leandro.projeto_petshop_web.exception.PetNotFoundException;
import com.leandro.projeto_petshop_web.exception.UsuarioNotFoundException;
import com.leandro.projeto_petshop_web.services.PetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/pets")
@Tag(name = "Pets", description = "Gerencia os pets do sistema, somente ADMINS podem buscar e alterar os pets.")
public class PetController {

    private final PetService petService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Procura todos os Pets", description = "Procura na base de dados todos os pets que já foram cadastrados no sistema.")
    public List<PetDto> findAllPets() throws PetNotFoundException {
        return petService.findAllPets();
    }

    @Operation(summary = "Procura Pet por ID", description = "Procura na base de dados se existe um pet cadastrado com esse Id, se não houver retorna uma exceção")
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public PetDto findById(@PathVariable Long id) throws PetNotFoundException {
        return petService.findPetById(id);
    }

    @Operation(summary = "Cria o Pet", description = "Recebe o DTO de Pet, após isso verifica se o Id do usuário informado está no sistema, se estiver salva o pet no banco de dados e se não encontrar nenhum usuário com o Id informado lança uma exceção.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PetDto createPet(@Valid @RequestBody PetDto pet) throws UsuarioNotFoundException {
        return petService.createPet(pet);
    }

    @Operation(summary = "Altera Pet por ID", description = "Procura na base de dados se existe um pet cadastrado com esse Id,se houver altera o pet com os dados passado no body do json e se não houver retorna uma exceção.")
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public PetDto updatePet(@PathVariable Long id,
                                @Valid @RequestBody PetDto pet) throws PetNotFoundException, UsuarioNotFoundException {

        return petService.updatePet(pet, id);
    }

    @Operation(summary = "Deleta Pet por ID", description = "Procura na base de dados se existe um pet cadastrado com esse Id, se houver o pet com o é deletado do banco de dados e se não houver retorna uma exceção.")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePet(@PathVariable Long id) throws PetNotFoundException {
        petService.deletePet(id);
    }

}

