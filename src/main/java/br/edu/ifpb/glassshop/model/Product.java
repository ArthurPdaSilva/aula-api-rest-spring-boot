package br.edu.ifpb.glassshop.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

// Camada MODEL: item do estoque da vidraçaria (tabela "products").
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerSquareMeter;

    // Quantidade disponível em estoque, em metros quadrados
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal stockSquareMeters;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPricePerSquareMeter() {
        return pricePerSquareMeter;
    }

    public void setPricePerSquareMeter(BigDecimal pricePerSquareMeter) {
        this.pricePerSquareMeter = pricePerSquareMeter;
    }

    public BigDecimal getStockSquareMeters() {
        return stockSquareMeters;
    }

    public void setStockSquareMeters(BigDecimal stockSquareMeters) {
        this.stockSquareMeters = stockSquareMeters;
    }
}
