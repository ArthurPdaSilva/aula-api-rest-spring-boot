package br.edu.ifpb.biblioteca.service;

import br.edu.ifpb.biblioteca.model.Livro;
import br.edu.ifpb.biblioteca.repository.LivroRepository;
import java.util.List;
import org.springframework.stereotype.Service;

// Camada SERVICE: regras de negócio. Não sabe nada de HTTP.
@Service
public class LivroService {

    private final LivroRepository repository;

    // Injeção de dependências por construtor: o Spring entrega o repository pronto.
    public LivroService(LivroRepository repository) {
        this.repository = repository;
    }

    public List<Livro> listar() {
        return repository.findAll();
    }

    public Livro cadastrar(Livro livro) {
        if (repository.existsByIsbn(livro.getIsbn())) {
            throw new IllegalArgumentException("Já existe um livro com esse ISBN");
        }
        return repository.save(livro);
    }
}
