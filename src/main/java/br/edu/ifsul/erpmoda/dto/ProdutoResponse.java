package br.edu.ifsul.erpmoda.dto;

import br.edu.ifsul.erpmoda.entity.Produto;
import br.edu.ifsul.erpmoda.entity.Tamanho;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record ProdutoResponse(
        Long id,
        String sku,
        String nome,
        String descricao,
        Tamanho tamanho,
        String cor,
        BigDecimal precoCusto,
        BigDecimal precoVenda,
        BigDecimal margemPercentual,
        Integer estoque,
        Integer estoqueMinimo,
        boolean estoqueBaixo,
        boolean ativo,
        Long categoriaId,
        String categoriaNome,
        Long fornecedorId,
        String fornecedorNome
) {

    public static ProdutoResponse de(Produto p) {
        return new ProdutoResponse(
                p.getId(), p.getSku(), p.getNome(), p.getDescricao(), p.getTamanho(), p.getCor(),
                p.getPrecoCusto(), p.getPrecoVenda(), margem(p.getPrecoCusto(), p.getPrecoVenda()),
                p.getEstoque(), p.getEstoqueMinimo(), p.isEstoqueBaixo(), Boolean.TRUE.equals(p.getAtivo()),
                p.getCategoria().getId(), p.getCategoria().getNome(),
                p.getFornecedor().getId(), p.getFornecedor().getRazaoSocial());
    }

    private static BigDecimal margem(BigDecimal custo, BigDecimal venda) {
        if (custo == null || venda == null || venda.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return venda.subtract(custo).multiply(BigDecimal.valueOf(100)).divide(venda, 1, RoundingMode.HALF_UP);
    }
}
