package br.edu.ifsul.erpmoda.service;

import br.edu.ifsul.erpmoda.dto.ExportacaoClientes;
import br.edu.ifsul.erpmoda.dto.ExportacaoProdutos;
import br.edu.ifsul.erpmoda.dto.ExportacaoVendas;
import br.edu.ifsul.erpmoda.entity.StatusVenda;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.stereotype.Service;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.dataformat.xml.XmlMapper;
import tools.jackson.dataformat.xml.XmlWriteFeature;

import java.nio.charset.StandardCharsets;

@Service
public class ExportacaoService {

    public enum Formato {
        JSON, XML;

        public String extensao() {
            return name().toLowerCase();
        }
    }

    private final ProdutoService produtoService;
    private final VendaService vendaService;
    private final ClienteService clienteService;

    private final JsonMapper jsonMapper = JsonMapper.builder()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .changeDefaultPropertyInclusion(i -> i.withValueInclusion(JsonInclude.Include.NON_NULL))
            .build();

    private final XmlMapper xmlMapper = XmlMapper.builder()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .enable(XmlWriteFeature.WRITE_XML_DECLARATION)
            .changeDefaultPropertyInclusion(i -> i.withValueInclusion(JsonInclude.Include.NON_NULL))
            .build();

    public ExportacaoService(ProdutoService produtoService, VendaService vendaService, ClienteService clienteService) {
        this.produtoService = produtoService;
        this.vendaService = vendaService;
        this.clienteService = clienteService;
    }

    public byte[] produtos(Formato formato, Long categoriaId, boolean somenteEstoqueBaixo) {
        return serializar(new ExportacaoProdutos(produtoService.listar(null, categoriaId, somenteEstoqueBaixo)), formato);
    }

    public byte[] vendas(Formato formato, StatusVenda status) {
        return serializar(new ExportacaoVendas(vendaService.listar(status)), formato);
    }

    public byte[] clientes(Formato formato) {
        return serializar(new ExportacaoClientes(clienteService.listar(null)), formato);
    }

    private byte[] serializar(Object dados, Formato formato) {
        String conteudo = formato == Formato.XML
                ? xmlMapper.writeValueAsString(dados)
                : jsonMapper.writeValueAsString(dados);
        return conteudo.getBytes(StandardCharsets.UTF_8);
    }
}
