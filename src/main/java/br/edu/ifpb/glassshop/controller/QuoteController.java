package br.edu.ifpb.glassshop.controller;

import br.edu.ifpb.glassshop.dto.QuoteRequest;
import br.edu.ifpb.glassshop.model.Quote;
import br.edu.ifpb.glassshop.service.QuoteService;
import jakarta.validation.Valid;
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
@RequestMapping("/quotes")
public class QuoteController {

    private final QuoteService service;

    public QuoteController(QuoteService service) {
        this.service = service;
    }

    @GetMapping
    public List<Quote> findAll(@RequestParam(required = false) String customer) {
        return service.findAll(customer);
    }

    @GetMapping("/{id}")
    public Quote findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<Quote> create(@Valid @RequestBody QuoteRequest request) {
        Quote created = service.create(request);
        return ResponseEntity.created(URI.create("/quotes/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    public Quote update(@PathVariable Long id, @Valid @RequestBody QuoteRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
