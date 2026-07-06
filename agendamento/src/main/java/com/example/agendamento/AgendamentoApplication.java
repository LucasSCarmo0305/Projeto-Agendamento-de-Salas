package com.example.agendamento;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.example.agendamento.model.Sala;
import com.example.agendamento.repository.SalaRepository;

@SpringBootApplication
public class AgendamentoApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgendamentoApplication.class, args);
    }

    // Este bloco vai rodar assim que o servidor ligar e vai inserir as 3 salas no banco!
    @Bean
    public CommandLineRunner carregarDadosIniciais(SalaRepository salaRepository) {
        return args -> {
            if (salaRepository.count() == 0) {
                salaRepository.save(new Sala("Laboratório de Informática 01", 30));
                salaRepository.save(new Sala("Sala de Estudos 02", 10));
                salaRepository.save(new Sala("Auditório Principal", 100));
                System.out.println("👉 Salas iniciais cadastradas com sucesso no banco de dados!");
            }
        };
    }
}