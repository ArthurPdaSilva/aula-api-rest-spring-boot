package br.edu.ifpb.vidracaria.repository;

import br.edu.ifpb.vidracaria.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

// Camada REPOSITORY: o Spring Data gera a implementação em tempo de execução.
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
}
