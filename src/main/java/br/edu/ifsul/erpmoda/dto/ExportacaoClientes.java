package br.edu.ifsul.erpmoda.dto;

import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import tools.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.time.LocalDateTime;
import java.util.List;

@JacksonXmlRootElement(localName = "clientes")
public record ExportacaoClientes(
        @JacksonXmlProperty(isAttribute = true) LocalDateTime geradoEm,
        @JacksonXmlProperty(isAttribute = true) int total,
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "cliente")
        List<ClienteResponse> clientes
) {
    public ExportacaoClientes(List<ClienteResponse> clientes) {
        this(LocalDateTime.now().withNano(0), clientes.size(), clientes);
    }
}
