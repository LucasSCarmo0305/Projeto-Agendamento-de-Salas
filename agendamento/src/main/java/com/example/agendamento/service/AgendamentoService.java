package com.example.agendamento.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.agendamento.model.Agendamento;
import com.example.agendamento.repository.AgendamentoRepository;

@Service
public class AgendamentoService {

    @Autowired
    private AgendamentoRepository agendamentoRepository;

    public List<Agendamento> listarTodos(){
        return agendamentoRepository.findAll();
    }

    public Agendamento salvar(Agendamento novoAgendamento){

        List<Agendamento> agendamentosExistentes = agendamentoRepository.findBySalaIdAndDataAndHorario(
                novoAgendamento.getSala().getId(),
                novoAgendamento.getData(),
                novoAgendamento.getHorario()
        );

        if (!agendamentosExistentes.isEmpty()) {
            throw new IllegalArgumentException("Erro: Esta sala já está reservada para este dia e horário!");
        }   

        return agendamentoRepository.save(novoAgendamento);
    }

    public void deletarPorId(Long id) {
        agendamentoRepository.deleteById(id);
    }

    public List<Agendamento> buscarPorNome(String nome) {
        return agendamentoRepository.findByNomeAlunoContainingIgnoreCase(nome);
    }
}
