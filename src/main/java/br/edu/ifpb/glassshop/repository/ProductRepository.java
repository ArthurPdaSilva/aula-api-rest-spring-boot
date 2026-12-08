package br.edu.ifpb.glassshop.repository;

import br.edu.ifpb.glassshop.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

// Camada REPOSITORY: o Spring Data gera a implementação em tempo de execução.
public interface ProductRepository extends JpaRepository<Product, Long> {
}
