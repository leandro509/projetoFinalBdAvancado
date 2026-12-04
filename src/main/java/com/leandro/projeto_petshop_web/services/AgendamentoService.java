package com.leandro.projeto_petshop_web.services;

import com.leandro.projeto_petshop_web.database.model.AgendamentoEntity;
import com.leandro.projeto_petshop_web.database.model.PetEntity;
import com.leandro.projeto_petshop_web.database.model.ServicoEntity;
import com.leandro.projeto_petshop_web.database.repository.AgendamentoRepository;
import com.leandro.projeto_petshop_web.database.repository.PetRepository;
import com.leandro.projeto_petshop_web.database.repository.ServicoRepository;
import com.leandro.projeto_petshop_web.dto.AgendamentoDto;
import com.leandro.projeto_petshop_web.exception.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
@Service
public class AgendamentoService {
    private final AgendamentoRepository agendamentoRepository;
    private final PetRepository petRepository;
    private final ServicoRepository servicoRepository;

    public AgendamentoDto createAgendamento(AgendamentoDto agendamentoDto) throws PetNotFoundException, BadRequestException, ServicoNotFoundException {
        // O MongoDB guarda datas com precisão de milissegundos: normaliza antes de comparar e salvar
        agendamentoDto.setData(agendamentoDto.getData().truncatedTo(ChronoUnit.MILLIS));

        PetEntity petEntity = petRepository.findById(agendamentoDto.getPetId())
                .orElseThrow(() -> new PetNotFoundException());

        List<AgendamentoEntity> agendamento = agendamentoRepository.findByDataAndPetPetId(agendamentoDto.getData(), agendamentoDto.getPetId());

        for (AgendamentoEntity agendamentos : agendamento) {
            if (agendamentos.getData().equals(agendamentoDto.getData())) {
                throw new BadRequestException("Já existe agendamento com essa data para o Pet");
            }
        }

        AgendamentoEntity agendamentoEntity = AgendamentoEntity.builder()
                .pet(petEntity)
                .servicos(buscarServicos(agendamentoDto.getServicoIds()))
                .data((agendamentoDto.getData()))
                .build();
        agendamentoRepository.save(agendamentoEntity);

        agendamentoDto.setId(agendamentoEntity.getId());
        return agendamentoDto;
    }

    public AgendamentoDto updateAgendamento(AgendamentoDto agendamentoDto, Long id) throws AgendamentoNotFoundException, BadRequestException, PetNotFoundException, ServicoNotFoundException {
        // O MongoDB guarda datas com precisão de milissegundos: normaliza antes de comparar e salvar
        agendamentoDto.setData(agendamentoDto.getData().truncatedTo(ChronoUnit.MILLIS));

        AgendamentoEntity agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() -> new AgendamentoNotFoundException());

        PetEntity petEntity = petRepository.findById(agendamentoDto.getPetId())
                .orElseThrow(() -> new PetNotFoundException());

        List<AgendamentoEntity> listaAgendamentos = agendamentoRepository.findByDataAndPetPetId(agendamentoDto.getData(), agendamentoDto.getPetId());

        for (AgendamentoEntity agendamentos : listaAgendamentos) {
            // Ignora o próprio agendamento: manter a mesma data não é conflito
            boolean ehOProprio = id.equals(agendamentos.getId());
            if (!ehOProprio && agendamentos.getData().equals(agendamentoDto.getData())) {
                throw new BadRequestException("Já existe agendamento marcado para essa data");
            }
        }

        agendamento.setPet(petEntity);
        agendamento.setData(agendamentoDto.getData());
        agendamento.setServicos(buscarServicos(agendamentoDto.getServicoIds()));

        agendamentoRepository.save(agendamento);

        agendamentoDto.setId(id);
        return agendamentoDto;
    }

    public void addServicos(Long agendamentoId, List<Long> servicosIds) throws AgendamentoNotFoundException, ServicoNotFoundException {
        AgendamentoEntity agendamento = agendamentoRepository.findById(agendamentoId)
                .orElseThrow(() -> new AgendamentoNotFoundException());

        agendamento.getServicos().addAll(buscarServicos(servicosIds));

        agendamentoRepository.save(agendamento);
    }

    public void addServico(Long agendamentoId, Long servicoId) throws AgendamentoNotFoundException, ServicoNotFoundException {
        AgendamentoEntity agendamento = agendamentoRepository.findById(agendamentoId)
                .orElseThrow(() -> new AgendamentoNotFoundException());

        ServicoEntity servico = servicoRepository.findById(servicoId)
                .orElseThrow(() -> new ServicoNotFoundException());

        agendamento.getServicos().add(servico);

        agendamentoRepository.save(agendamento);
    }

    public AgendamentoDto findAgendamentoById(Long id) throws AgendamentoNotFoundException {
        AgendamentoEntity agendamento = agendamentoRepository.findById(id).orElseThrow(() -> new AgendamentoNotFoundException());
        return toDto(agendamento);
    }

    public List<AgendamentoDto> findAllAgendamentos() {
        List<AgendamentoDto> agendamentoDtos = new ArrayList<>();
        for (AgendamentoEntity agendamentoEntity : agendamentoRepository.findAll()) {
            agendamentoDtos.add(toDto(agendamentoEntity));
        }
        return agendamentoDtos;
    }

    public void deleteAgendamento(Long id) throws AgendamentoNotFoundException {
        if (agendamentoRepository.existsById(id) == true) {
            agendamentoRepository.deleteById(id);
        } else {
            throw new AgendamentoNotFoundException();
        }
    }

    private Set<ServicoEntity> buscarServicos(List<Long> servicoIds) throws ServicoNotFoundException {
        Set<ServicoEntity> servicos = new HashSet<>();
        for (Long servicoId : servicoIds) {
            ServicoEntity servico = servicoRepository.findById(servicoId)
                    .orElseThrow(() -> new ServicoNotFoundException());
            servicos.add(servico);
        }
        return servicos;
    }

    private AgendamentoDto toDto(AgendamentoEntity agendamento) {
        AgendamentoDto agendamentoDto = new AgendamentoDto();
        agendamentoDto.setId(agendamento.getId());
        agendamentoDto.setData(agendamento.getData());
        // Antes era setPetId(agendamento.getId()): devolvia o id do agendamento no lugar do pet
        if (agendamento.getPet() != null) {
            agendamentoDto.setPetId(agendamento.getPet().getPetId());
        }
        List<Long> servicosIds = new ArrayList<>();
        if (agendamento.getServicos() != null) {
            agendamento.getServicos().forEach(servico -> servicosIds.add(servico.getServicoId()));
        }
        agendamentoDto.setServicoIds(servicosIds);
        return agendamentoDto;
    }
}
