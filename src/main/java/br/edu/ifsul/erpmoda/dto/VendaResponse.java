package br.edu.ifsul.erpmoda.dto;

import br.edu.ifsul.erpmoda.entity.FormaPagamento;
import br.edu.ifsul.erpmoda.entity.StatusVenda;
import br.edu.ifsul.erpmoda.entity.Venda;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record VendaResponse(
        Long id,
        Long clienteId,
        String clienteNome,
        LocalDateTime dataVenda,
        StatusVenda status,
        FormaPagamento formaPagamento,
        BigDecimal subtotal,
        BigDecimal desconto,
        BigDecimal valorTotal,
        String observacao,
        int totalPecas,
        @JacksonXmlElementWrapper(localName = "itens")
        @JacksonXmlProperty(localName = "item")
        List<ItemVendaResponse> itens
) {

    public static VendaResponse de(Venda v) {
        List<ItemVendaResponse> itens = v.getItens().stream().map(ItemVendaResponse::de).toList();
        int pecas = v.getItens().stream().mapToInt(i -> i.getQuantidade()).sum();
        return new VendaResponse(v.getId(), v.getCliente().getId(), v.getCliente().getNome(), v.getDataVenda(),
                v.getStatus(), v.getFormaPagamento(), v.getSubtotal(), v.getDesconto(), v.getValorTotal(),
                v.getObservacao(), pecas, itens);
    }
}
