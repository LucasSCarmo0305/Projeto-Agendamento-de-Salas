package com.example.agendamento.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.agendamento.model.Agendamento;

@Repository
public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    // Método personalizado para a nossa regra de negócio fundamental!
    List<Agendamento> findBySalaIdAndDataAndHorario(Long salaId, LocalDate data, LocalTime horario);
    List<Agendamento> findByNomeAlunoContainingIgnoreCase(String nomeAluno);
}