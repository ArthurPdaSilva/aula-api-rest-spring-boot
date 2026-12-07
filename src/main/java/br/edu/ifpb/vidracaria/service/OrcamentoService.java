package br.edu.ifpb.vidracaria.service;

import br.edu.ifpb.vidracaria.dto.OrcamentoRequest;
import br.edu.ifpb.vidracaria.model.Orcamento;
import br.edu.ifpb.vidracaria.model.Produto;
import br.edu.ifpb.vidracaria.repository.OrcamentoRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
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

    // READ (lista, com filtro opcional por cliente)
    public List<Orcamento> listar(String cliente) {
        if (cliente == null || cliente.isBlank()) {
            return repository.findAll();
        }
        return repository.findByClienteContainingIgnoreCase(cliente);
    }

    // READ (um só)
    public Orcamento buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Orçamento não encontrado"));
    }

    // CREATE
    public Orcamento criar(OrcamentoRequest dados) {
        Orcamento orcamento = new Orcamento();
        orcamento.setData(LocalDate.now());
        preencher(orcamento, dados);
        return repository.save(orcamento);
    }

    // UPDATE: recalcula o valor com as novas medidas/produto
    public Orcamento atualizar(Long id, OrcamentoRequest dados) {
        Orcamento orcamento = buscar(id);
        preencher(orcamento, dados);
        return repository.save(orcamento);
    }

    // DELETE
    public void excluir(Long id) {
        Orcamento orcamento = buscar(id);
        repository.delete(orcamento);
    }

    // Regras de negócio usadas no CREATE e no UPDATE
    private void preencher(Orcamento orcamento, OrcamentoRequest dados) {
        Produto produto = produtoService.buscar(dados.produtoId());

        // Regra 1: a área da peça é largura x altura
        BigDecimal area = dados.largura().multiply(dados.altura());

        // Regra 2: só orça se houver vidro suficiente no estoque
        if (area.compareTo(produto.getEstoqueMetrosQuadrados()) > 0) {
            throw new IllegalArgumentException("Estoque insuficiente para " + produto.getNome());
        }

        // Regra 3: valor = área x preço do metro quadrado
        BigDecimal valor = area.multiply(produto.getPrecoMetroQuadrado()).setScale(2, RoundingMode.HALF_UP);

        orcamento.setCliente(dados.cliente());
        orcamento.setProduto(produto);
        orcamento.setLargura(dados.largura());
        orcamento.setAltura(dados.altura());
        orcamento.setValorTotal(valor);
    }
}
