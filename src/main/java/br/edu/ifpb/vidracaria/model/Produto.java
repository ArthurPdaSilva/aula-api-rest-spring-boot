package br.edu.ifpb.vidracaria.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

// Camada MODEL: item do estoque da vidraçaria (tabela "produtos").
@Entity
@Table(name = "produtos")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precoMetroQuadrado;

    // Quantidade disponível em estoque, em metros quadrados
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal estoqueMetrosQuadrados;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public BigDecimal getPrecoMetroQuadrado() {
        return precoMetroQuadrado;
    }

    public void setPrecoMetroQuadrado(BigDecimal precoMetroQuadrado) {
        this.precoMetroQuadrado = precoMetroQuadrado;
    }

    public BigDecimal getEstoqueMetrosQuadrados() {
        return estoqueMetrosQuadrados;
    }

    public void setEstoqueMetrosQuadrados(BigDecimal estoqueMetrosQuadrados) {
        this.estoqueMetrosQuadrados = estoqueMetrosQuadrados;
    }
}
