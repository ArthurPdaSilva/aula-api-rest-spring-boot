package br.edu.ifpb.glassshop.service;

import br.edu.ifpb.glassshop.exception.ResourceNotFoundException;
import br.edu.ifpb.glassshop.model.Product;
import br.edu.ifpb.glassshop.repository.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<Product> findAll() {
        return repository.findAll();
    }

    public Product findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
    }
}
