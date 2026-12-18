package br.edu.ifsul.erpmoda.dto;

import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import tools.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.time.LocalDateTime;
import java.util.List;

@JacksonXmlRootElement(localName = "produtos")
public record ExportacaoProdutos(
        @JacksonXmlProperty(isAttribute = true) LocalDateTime geradoEm,
        @JacksonXmlProperty(isAttribute = true) int total,
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "produto")
        List<ProdutoResponse> produtos
) {
    public ExportacaoProdutos(List<ProdutoResponse> produtos) {
        this(LocalDateTime.now().withNano(0), produtos.size(), produtos);
    }
}
