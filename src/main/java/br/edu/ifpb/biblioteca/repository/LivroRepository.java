package br.edu.ifpb.biblioteca.repository;

import br.edu.ifpb.biblioteca.model.Livro;
import org.springframework.data.jpa.repository.JpaRepository;

// Camada REPOSITORY: acesso a dados. O Spring Data gera a implementação em tempo de execução.
public interface LivroRepository extends JpaRepository<Livro, Long> {

    // Consulta derivada do nome do método: SELECT ... WHERE isbn = ?
    boolean existsByIsbn(String isbn);
}
