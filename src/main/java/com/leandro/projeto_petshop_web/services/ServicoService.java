package com.leandro.projeto_petshop_web.services;

import com.leandro.projeto_petshop_web.database.model.AgendamentoEntity;
import com.leandro.projeto_petshop_web.database.model.ServicoEntity;
import com.leandro.projeto_petshop_web.database.repository.ServicoRepository;
import com.leandro.projeto_petshop_web.dto.ServicoDto;
import com.leandro.projeto_petshop_web.exception.BadRequestException;
import com.leandro.projeto_petshop_web.exception.NotFoundException;
import com.leandro.projeto_petshop_web.exception.ServicoNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
public class ServicoService {
    private final ServicoRepository servicoRepository;

    public ServicoDto createServico(ServicoDto servicoDto) throws BadRequestException {

        // Só pode criar se ainda NÃO existir um serviço com esse nome
        if (servicoRepository.findByNomeServico(servicoDto.getNomeServico()).isPresent()) {
            throw new BadRequestException("Já existe serviço cadastrado com esse nome");
        }

        ServicoEntity servicoEntity = ServicoEntity.builder()
                .nomeServico(servicoDto.getNomeServico())
                .preco(servicoDto.getPreco())
                .build();
        servicoRepository.save(servicoEntity);

        servicoDto.setId(servicoEntity.getServicoId());
        return servicoDto;
    }

    public ServicoDto updateServico(ServicoDto servicoDto, Long id) throws ServicoNotFoundException {
        if (servicoRepository.existsById(id) == true) {
            ServicoEntity servicoEntity = servicoRepository.getReferenceById(id);
            servicoEntity.setNomeServico(servicoDto.getNomeServico());
            servicoEntity.setPreco(servicoDto.getPreco());
            servicoRepository.save(servicoEntity);
        } else {
            throw new ServicoNotFoundException();
        }
        servicoDto.setId(id);
        return servicoDto;
    }

    public List<ServicoDto> findAllServicos() {
        List<ServicoDto> servicosDto = new ArrayList<>();
        for (ServicoEntity servicoEntity : servicoRepository.findAll()) {
            servicosDto.add(toDto(servicoEntity));
        }
        return servicosDto;
    }

    public ServicoDto findServicoById(Long id) throws NotFoundException {
        ServicoEntity servico = servicoRepository.findById(id).orElseThrow(() -> new NotFoundException("Serviço não encontrado"));
        return toDto(servico);
    }

    public void deleteServico(Long id) throws ServicoNotFoundException {
        if (servicoRepository.existsById(id) == true) {
            servicoRepository.deleteById(id);
        } else {
            throw new ServicoNotFoundException();
        }
    }

    private ServicoDto toDto(ServicoEntity servicoEntity) {
        ServicoDto servicoDto = new ServicoDto();
        servicoDto.setId(servicoEntity.getServicoId());
        servicoDto.setNomeServico(servicoEntity.getNomeServico());
        servicoDto.setPreco(servicoEntity.getPreco());

        List<Long> agendamentoIds = new ArrayList<>();
        if (servicoEntity.getAgendamentos() != null) {
            for (AgendamentoEntity agendamentoEntity : servicoEntity.getAgendamentos()) {
                agendamentoIds.add(agendamentoEntity.getId());
            }
        }
        servicoDto.setAgendamentosIds(agendamentoIds);
        return servicoDto;
    }
}
