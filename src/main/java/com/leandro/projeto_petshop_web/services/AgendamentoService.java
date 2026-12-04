package com.leandro.projeto_petshop_web.services;

import com.leandro.projeto_petshop_web.database.model.AgendamentoEntity;
import com.leandro.projeto_petshop_web.database.model.PetEntity;
import com.leandro.projeto_petshop_web.database.model.ServicoEntity;
import com.leandro.projeto_petshop_web.database.repository.AgendamentoRepository;
import com.leandro.projeto_petshop_web.database.repository.PetRepository;
import com.leandro.projeto_petshop_web.database.repository.ServicoRepository;
import com.leandro.projeto_petshop_web.dto.AgendamentoDto;
import com.leandro.projeto_petshop_web.dto.PetDto;
import com.leandro.projeto_petshop_web.exception.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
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
        Set<ServicoEntity> servicos = new HashSet<>();

        PetEntity petEntity = petRepository.findById(agendamentoDto.getPetId())
                .orElseThrow(() -> new PetNotFoundException());

        List<AgendamentoEntity> agendamento = agendamentoRepository.findByDataAndPetPetId(agendamentoDto.getData(), agendamentoDto.getPetId());

        for (AgendamentoEntity agendamentos : agendamento) {
            if (agendamentos.getData().equals(agendamentoDto.getData())) {
                throw new BadRequestException("Já existe agendamento com essa data para o Pet");
            }
        }

        for (Long servicoId : agendamentoDto.getServicoIds()) {
            ServicoEntity servico = servicoRepository.findById(servicoId)
                    .orElseThrow(() -> new ServicoNotFoundException());

            servicos.add(servico);
        }

        AgendamentoEntity agendamentoEntity = AgendamentoEntity.builder()
                .pet(petEntity)
                .servicos(servicos)
                .data((agendamentoDto.getData()))
                .build();
        agendamentoRepository.save(agendamentoEntity);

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
            if (agendamentos.getData().equals(agendamentoDto.getData())) {
                throw new BadRequestException("Já existe agendamento marcado para essa data");
            }
        }

        Set<ServicoEntity> servicos = new HashSet<>();

        for (Long servicoId : agendamentoDto.getServicoIds()) {
            ServicoEntity servico = servicoRepository.findById(servicoId)
                    .orElseThrow(() -> new ServicoNotFoundException());

            servicos.add(servico);
        }

        agendamento.setPet(petEntity);
        agendamento.setData(agendamentoDto.getData());
        agendamento.setServicos(servicos);

        agendamentoRepository.save(agendamento);
        return agendamentoDto;
    }

    public void addServicos(Long agendamentoId, List<Long> servicosIds) throws AgendamentoNotFoundException, ServicoNotFoundException {
        AgendamentoEntity agendamento = agendamentoRepository.findById(agendamentoId)
                .orElseThrow(() -> new AgendamentoNotFoundException());

        Set<ServicoEntity> servicos = new HashSet<>();

        for (Long id : servicosIds) {
            ServicoEntity servico = servicoRepository.findById(id)
                    .orElseThrow(() -> new ServicoNotFoundException());

            servicos.add(servico);
        }

        agendamento.getServicos().addAll(servicos);

        agendamentoRepository.save(agendamento);
    }

    public void addServico(Long agendamentoId, Long servicoId) throws AgendamentoNotFoundException, ServicoNotFoundException {
        AgendamentoDto agendamentoDto = new AgendamentoDto();
        AgendamentoEntity agendamento = agendamentoRepository.findById(agendamentoId)
                .orElseThrow(() -> new AgendamentoNotFoundException());

        ServicoEntity servico = servicoRepository.findById(servicoId)
                .orElseThrow(() -> new ServicoNotFoundException());

        Set<ServicoEntity> servicos = new HashSet<>();
        servicos.add(servico);

        agendamento.getServicos().addAll(servicos);

        agendamentoRepository.save(agendamento);
        agendamentoDto.setData(agendamentoDto.getData());
        agendamentoDto.setPetId(agendamentoDto.getPetId());
        List<Long> servicosIds = new ArrayList<>();
        for (ServicoEntity idServicos : servicos) {
            servicosIds.add(idServicos.getServicoId());
        }
        agendamentoDto.setServicoIds(servicosIds);
    }

    public AgendamentoDto findAgendamentoById(Long id) throws AgendamentoNotFoundException {
        AgendamentoDto agendamentoDto = new AgendamentoDto();
        AgendamentoEntity agendamento = agendamentoRepository.findById(id).orElseThrow(() -> new AgendamentoNotFoundException());
        agendamentoDto.setData(agendamento.getData());
        agendamentoDto.setPetId(agendamento.getId());
        List<Long> servicosIds = new ArrayList<>();
        agendamento.getServicos().forEach(servico -> {
            servicosIds.add(servico.getServicoId());
        });
        agendamentoDto.setServicoIds(servicosIds);
        return agendamentoDto;
    }

    public List<AgendamentoDto> findAllAgendamentos() {
            List<AgendamentoDto> agendamentoDtos = new ArrayList<>();
        for(AgendamentoEntity agendamentoEntity : agendamentoRepository.findAll()){
            AgendamentoDto novoAgendamento = new  AgendamentoDto();
            novoAgendamento.setData(agendamentoEntity.getData());
            novoAgendamento.setPetId(agendamentoEntity.getPet().getPetId());
            List<Long> servicosIds = new ArrayList<>();
            agendamentoEntity.getServicos().forEach(servico -> {
               servicosIds.add(servico.getServicoId());
            });
            novoAgendamento.setServicoIds(servicosIds);
            agendamentoDtos.add(novoAgendamento);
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
}
