package br.edu.ifpb.glassshop.repository;

import br.edu.ifpb.glassshop.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

// Camada REPOSITORY: acesso aos dados dos produtos.
public interface ProductRepository extends JpaRepository<Product, Long> {
}
