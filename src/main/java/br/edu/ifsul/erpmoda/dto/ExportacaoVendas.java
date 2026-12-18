package br.edu.ifsul.erpmoda.dto;

import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import tools.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.time.LocalDateTime;
import java.util.List;

@JacksonXmlRootElement(localName = "vendas")
public record ExportacaoVendas(
        @JacksonXmlProperty(isAttribute = true) LocalDateTime geradoEm,
        @JacksonXmlProperty(isAttribute = true) int total,
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "venda")
        List<VendaResponse> vendas
) {
    public ExportacaoVendas(List<VendaResponse> vendas) {
        this(LocalDateTime.now().withNano(0), vendas.size(), vendas);
    }
}
