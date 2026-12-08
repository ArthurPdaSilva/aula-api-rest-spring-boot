package br.edu.ifpb.glassshop.repository;

import br.edu.ifpb.glassshop.model.Quote;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

// Ninguém implementa esta interface no projeto: o Spring Data cria a implementação
// quando a aplicação sobe.
public interface QuoteRepository extends JpaRepository<Quote, Long> {

    // Consulta derivada do nome do método:
    // ... WHERE UPPER(customer) LIKE UPPER('%' || ? || '%')
    List<Quote> findByCustomerContainingIgnoreCase(String customer);
}
