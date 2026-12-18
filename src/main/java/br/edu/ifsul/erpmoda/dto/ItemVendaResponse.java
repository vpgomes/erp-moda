package br.edu.ifsul.erpmoda.dto;

import br.edu.ifsul.erpmoda.entity.ItemVenda;
import br.edu.ifsul.erpmoda.entity.Tamanho;

import java.math.BigDecimal;

public record ItemVendaResponse(Long id, Long produtoId, String sku, String produtoNome, Tamanho tamanho,
                                String cor, Integer quantidade, BigDecimal precoUnitario, BigDecimal subtotal) {

    public static ItemVendaResponse de(ItemVenda i) {
        var p = i.getProduto();
        return new ItemVendaResponse(i.getId(), p.getId(), p.getSku(), p.getNome(), p.getTamanho(), p.getCor(),
                i.getQuantidade(), i.getPrecoUnitario(), i.getSubtotal());
    }
}
