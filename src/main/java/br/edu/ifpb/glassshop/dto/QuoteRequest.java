package br.edu.ifpb.glassshop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

// Dados que o cliente envia para criar ou alterar um orçamento (o valor é calculado pelo service).
// As anotações validam o formato dos dados; o controller pede a validação com @Valid.
public record QuoteRequest(
        @NotBlank String customer,
        @NotNull Long productId,
        @NotNull @Positive BigDecimal width,
        @NotNull @Positive BigDecimal height) {
}
