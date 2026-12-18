package br.edu.ifsul.erpmoda.dto;

import java.math.BigDecimal;

public record ProdutoRanking(Long produtoId, String sku, String nome, Long quantidade, BigDecimal faturamento) {
}
