package br.edu.ifsul.erpmoda.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(
        BigDecimal faturamento,
        long totalVendas,
        BigDecimal ticketMedio,
        long pecasVendidas,
        long totalProdutos,
        long totalClientes,
        long unidadesEmEstoque,
        BigDecimal valorEstoqueCusto,
        List<ProdutoResponse> estoqueBaixo,
        List<ProdutoRanking> maisVendidos,
        List<VendaResponse> ultimasVendas
) {
}
