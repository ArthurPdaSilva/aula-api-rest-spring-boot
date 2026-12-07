package br.edu.ifpb.vidracaria.repository;

import br.edu.ifpb.vidracaria.model.Orcamento;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrcamentoRepository extends JpaRepository<Orcamento, Long> {

    // Consulta derivada do nome do método: SELECT ... WHERE cliente ILIKE %?%
    List<Orcamento> findByClienteContainingIgnoreCase(String cliente);
}
