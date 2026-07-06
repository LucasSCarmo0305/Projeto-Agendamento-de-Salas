package com.example.agendamento.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.agendamento.model.Agendamento;
import com.example.agendamento.service.AgendamentoService;

@RestController
@RequestMapping("/api/agendamentos")
@CrossOrigin(origins = "*", allowedHeaders = "*") // Permite que seu HTML/JS frontend converse com o Java sem bloqueios de segurança
public class AgendamentoController {

    @Autowired
    private AgendamentoService agendamentoService;

    // Rota para LISTAR todos os agendamentos (GET http://localhost:8080/api/agendamentos)
    @GetMapping
    public List<Agendamento> listar() {
        return agendamentoService.listarTodos();
    }

    // Rota para CRIAR um novo agendamento (POST http://localhost:8080/api/agendamentos)
    @PostMapping
    public ResponseEntity<?> criar(@RequestBody Agendamento agendamento) {
        try {
            // Tenta salvar usando a regra de negócio do Service
            Agendamento salvo = agendamentoService.salvar(agendamento);
            return ResponseEntity.ok(salvo);
        } catch (RuntimeException e) {
            // Se o Service disparar aquele erro de horário ocupado, captura aqui e devolve pro usuário
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Rota para DELETAR um agendamento pelo ID (DELETE http://localhost:8090/api/agendamentos/1)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletar(@PathVariable Long id) {
        try {
            // O Spring JPA já tem o método de deletar pronto por padrão
            agendamentoService.deletarPorId(id); 
            return ResponseEntity.ok("Agendamento deletado com sucesso!");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("Erro ao deletar: " + e.getMessage());
        }
    }

    // Rota para PESQUISAR agendamentos pelo nome do aluno (GET http://localhost:8090/api/agendamentos/pesquisa?nome=Lucas)
    @GetMapping("/pesquisa")
    public List<Agendamento> pesquisarPorNome(@RequestParam String nome) {
        return agendamentoService.buscarPorNome(nome);
    }
}