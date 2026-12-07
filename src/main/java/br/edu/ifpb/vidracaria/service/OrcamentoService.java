package br.edu.ifpb.vidracaria.service;

import br.edu.ifpb.vidracaria.dto.NovoOrcamentoRequest;
import br.edu.ifpb.vidracaria.model.Orcamento;
import br.edu.ifpb.vidracaria.model.Produto;
import br.edu.ifpb.vidracaria.repository.OrcamentoRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

// Camada SERVICE: regras de negócio do orçamento. Não sabe nada de HTTP.
@Service
public class OrcamentoService {

    private final OrcamentoRepository repository;
    private final ProdutoService produtoService;

    // Injeção de dependências por construtor: o Spring entrega as dependências prontas.
    public OrcamentoService(OrcamentoRepository repository, ProdutoService produtoService) {
        this.repository = repository;
        this.produtoService = produtoService;
    }

    public List<Orcamento> listar(String cliente) {
        if (cliente == null || cliente.isBlank()) {
            return repository.findAll();
        }
        return repository.findByClienteContainingIgnoreCase(cliente);
    }

    public Orcamento criar(NovoOrcamentoRequest dados) {
        Produto produto = produtoService.buscar(dados.produtoId());

        // Regra 1: a área da peça é largura x altura
        BigDecimal area = dados.largura().multiply(dados.altura());

        // Regra 2: só orça se houver vidro suficiente no estoque
        if (area.compareTo(produto.getEstoqueMetrosQuadrados()) > 0) {
            throw new IllegalArgumentException("Estoque insuficiente para " + produto.getNome());
        }

        // Regra 3: valor = área x preço do metro quadrado
        BigDecimal valor = area.multiply(produto.getPrecoMetroQuadrado()).setScale(2, RoundingMode.HALF_UP);

        Orcamento orcamento = new Orcamento();
        orcamento.setCliente(dados.cliente());
        orcamento.setProduto(produto);
        orcamento.setLargura(dados.largura());
        orcamento.setAltura(dados.altura());
        orcamento.setValorTotal(valor);
        orcamento.setData(LocalDate.now());
        return repository.save(orcamento);
    }
}
