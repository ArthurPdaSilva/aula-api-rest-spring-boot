package br.edu.ifpb.glassshop.service;

import br.edu.ifpb.glassshop.dto.QuoteRequest;
import br.edu.ifpb.glassshop.exception.BusinessRuleException;
import br.edu.ifpb.glassshop.exception.ResourceNotFoundException;
import br.edu.ifpb.glassshop.model.Product;
import br.edu.ifpb.glassshop.model.Quote;
import br.edu.ifpb.glassshop.repository.QuoteRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

// Camada SERVICE: regras de negócio do orçamento. Não sabe nada de HTTP.
@Service
public class QuoteService {

    private final QuoteRepository repository;
    private final ProductService productService;

    // Injeção de dependências por construtor: o Spring entrega as dependências prontas.
    public QuoteService(QuoteRepository repository, ProductService productService) {
        this.repository = repository;
        this.productService = productService;
    }

    // READ (lista, com filtro opcional por cliente)
    public List<Quote> findAll(String customer) {
        if (customer == null || customer.isBlank()) {
            return repository.findAll();
        }
        return repository.findByCustomerContainingIgnoreCase(customer);
    }

    // READ (um só)
    public Quote findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quote not found"));
    }

    // CREATE
    public Quote create(QuoteRequest request) {
        Quote quote = new Quote();
        quote.setIssueDate(LocalDate.now());
        fill(quote, request);
        return repository.save(quote);
    }

    // UPDATE: recalcula o valor com as novas medidas/produto
    public Quote update(Long id, QuoteRequest request) {
        Quote quote = findById(id);
        fill(quote, request);
        return repository.save(quote);
    }

    // DELETE
    public void delete(Long id) {
        repository.delete(findById(id));
    }

    // Regras de negócio usadas no CREATE e no UPDATE
    private void fill(Quote quote, QuoteRequest request) {
        Product product = productService.findById(request.productId());

        // Regra 1: a área da peça é largura x altura
        BigDecimal area = request.width().multiply(request.height());

        // Regra 2: só orça se houver vidro suficiente no estoque
        if (area.compareTo(product.getStockSquareMeters()) > 0) {
            throw new BusinessRuleException("Insufficient stock for " + product.getName());
        }

        // Regra 3: valor = área x preço do metro quadrado
        BigDecimal totalPrice = area.multiply(product.getPricePerSquareMeter()).setScale(2, RoundingMode.HALF_UP);

        quote.setCustomer(request.customer());
        quote.setProduct(product);
        quote.setWidth(request.width());
        quote.setHeight(request.height());
        quote.setTotalPrice(totalPrice);
    }
}
