package br.edu.ifpb.vidracaria.dto;

import java.math.BigDecimal;

// Dados que o cliente envia para criar ou alterar um orçamento (o valor é calculado pelo service).
public record OrcamentoRequest(String cliente, Long produtoId, BigDecimal largura, BigDecimal altura) {
}
