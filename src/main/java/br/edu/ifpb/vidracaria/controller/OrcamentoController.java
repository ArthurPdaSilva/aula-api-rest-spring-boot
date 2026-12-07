package br.edu.ifpb.vidracaria.controller;

import br.edu.ifpb.vidracaria.dto.NovoOrcamentoRequest;
import br.edu.ifpb.vidracaria.model.Orcamento;
import br.edu.ifpb.vidracaria.service.OrcamentoService;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Camada CONTROLLER: recebe a requisição HTTP, chama o service e devolve a resposta.
@RestController
@RequestMapping("/orcamentos")
public class OrcamentoController {

    private final OrcamentoService service;

    public OrcamentoController(OrcamentoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Orcamento> listar(@RequestParam(required = false) String cliente) {
        return service.listar(cliente);
    }

    @PostMapping
    public ResponseEntity<Orcamento> criar(@RequestBody NovoOrcamentoRequest dados) {
        Orcamento criado = service.criar(dados);
        return ResponseEntity.created(URI.create("/orcamentos/" + criado.getId())).body(criado);
    }
}
