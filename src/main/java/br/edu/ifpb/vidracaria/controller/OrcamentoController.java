package br.edu.ifpb.vidracaria.controller;

import br.edu.ifpb.vidracaria.dto.OrcamentoRequest;
import br.edu.ifpb.vidracaria.model.Orcamento;
import br.edu.ifpb.vidracaria.service.OrcamentoService;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Camada CONTROLLER: recebe a requisição HTTP, chama o service e devolve a resposta.
// CRUD completo: Create (POST), Read (GET), Update (PUT) e Delete (DELETE).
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

    @GetMapping("/{id}")
    public Orcamento buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<Orcamento> criar(@RequestBody OrcamentoRequest dados) {
        Orcamento criado = service.criar(dados);
        return ResponseEntity.created(URI.create("/orcamentos/" + criado.getId())).body(criado);
    }

    @PutMapping("/{id}")
    public Orcamento atualizar(@PathVariable Long id, @RequestBody OrcamentoRequest dados) {
        return service.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
