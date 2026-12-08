package br.edu.ifpb.glassshop.dto;

import java.math.BigDecimal;

// Dados que o cliente envia para criar ou alterar um orçamento (o valor é calculado pelo service).
public record QuoteRequest(String customer, Long productId, BigDecimal width, BigDecimal height) {
}
