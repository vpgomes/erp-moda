package br.edu.ifsul.erpmoda;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:erp-teste;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
@Transactional
class ErpModaApplicationTests {

    @Autowired
    MockMvc mvc;

    @Test
    void listaProdutosDaCargaInicial() throws Exception {
        mvc.perform(get("/api/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(14)))
                .andExpect(jsonPath("$[0].categoriaNome").exists());
    }

    @Test
    void criaCategoriaERetorna201() throws Exception {
        mvc.perform(post("/api/categorias").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Moda praia\",\"descricao\":\"Biquínis e sungas\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/categorias/")))
                .andExpect(jsonPath("$.nome").value("Moda praia"));
    }

    @Test
    void validaCamposObrigatoriosDoProduto() throws Exception {
        mvc.perform(post("/api/produtos").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.sku").exists())
                .andExpect(jsonPath("$.campos.precoVenda").exists());
    }

    @Test
    void naoAceitaSkuDuplicado() throws Exception {
        String json = """
                {"sku":"cam-bas-p-br","nome":"Outra","tamanho":"P","cor":"Branco","precoCusto":10,
                 "precoVenda":20,"estoque":1,"estoqueMinimo":0,"categoriaId":1,"fornecedorId":1}""";
        mvc.perform(post("/api/produtos").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem", containsString("já está em uso")));
    }

    @Test
    void vendaBaixaEstoqueECancelamentoDevolve() throws Exception {
        mvc.perform(get("/api/produtos/2")).andExpect(jsonPath("$.estoque").value(37));

        String venda = """
                {"clienteId":4,"formaPagamento":"PIX","desconto":0,
                 "itens":[{"produtoId":2,"quantidade":2},{"produtoId":2,"quantidade":1}]}""";
        String resposta = mvc.perform(post("/api/vendas").contentType(MediaType.APPLICATION_JSON).content(venda))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.itens", hasSize(1)))
                .andExpect(jsonPath("$.totalPecas").value(3))
                .andExpect(jsonPath("$.valorTotal").value(149.70))
                .andReturn().getResponse().getContentAsString();
        String id = resposta.replaceAll("^\\{\"id\":(\\d+).*", "$1");

        mvc.perform(get("/api/produtos/2")).andExpect(jsonPath("$.estoque").value(34));

        mvc.perform(patch("/api/vendas/" + id + "/cancelar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADA"));
        mvc.perform(get("/api/produtos/2")).andExpect(jsonPath("$.estoque").value(37));
    }

    @Test
    void naoVendeAlemDoEstoque() throws Exception {
        mvc.perform(post("/api/vendas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clienteId\":1,\"formaPagamento\":\"PIX\",\"itens\":[{\"produtoId\":9,\"quantidade\":50}]}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem", containsString("Estoque insuficiente")));
    }

    @Test
    void descontoNaoPodePassarDoSubtotal() throws Exception {
        mvc.perform(post("/api/vendas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clienteId\":1,\"formaPagamento\":\"PIX\",\"desconto\":1000,\"itens\":[{\"produtoId\":1,\"quantidade\":1}]}"))
                .andExpect(status().isConflict());
    }

    @Test
    void naoExcluiCategoriaComProdutos() throws Exception {
        mvc.perform(delete("/api/categorias/1")).andExpect(status().isConflict());
    }

    @Test
    void naoExcluiVendaConcluida() throws Exception {
        mvc.perform(delete("/api/vendas/1")).andExpect(status().isConflict());
    }

    @Test
    void retorna404ParaRegistroInexistente() throws Exception {
        mvc.perform(get("/api/clientes/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem", containsString("não encontrado")));
    }

    @Test
    void exportaProdutosEmXml() throws Exception {
        mvc.perform(get("/api/exportar/produtos").param("formato", "xml"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString(".xml")))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(content().string(containsString("<produtos")))
                .andExpect(content().string(containsString("<sku>CAM-BAS-P-BR</sku>")));
    }

    @Test
    void exportaVendasEmJson() throws Exception {
        mvc.perform(get("/api/exportar/vendas").param("formato", "json"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString(".json")))
                .andExpect(jsonPath("$.total").value(4))
                .andExpect(jsonPath("$.vendas[0].itens").isArray());
    }

    @Test
    void rejeitaFormatoDeExportacaoInvalido() throws Exception {
        mvc.perform(get("/api/exportar/vendas").param("formato", "csv")).andExpect(status().isBadRequest());
    }

    @Test
    void tipoDeConteudoNaoSuportadoRetorna415() throws Exception {
        mvc.perform(post("/api/categorias").contentType(MediaType.TEXT_PLAIN).content("x"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void edicaoDoProdutoNaoAlteraEstoque() throws Exception {
        String json = """
                {"sku":"CAM-BAS-M-BR","nome":"Camiseta Básica Algodão","tamanho":"M","cor":"Branco","precoCusto":18.90,
                 "precoVenda":54.90,"estoque":999,"estoqueMinimo":8,"categoriaId":1,"fornecedorId":1}""";
        mvc.perform(put("/api/produtos/2").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precoVenda").value(54.90))
                .andExpect(jsonPath("$.estoque").value(37));
    }

    @Test
    void buscaClientePorCpfComMascara() throws Exception {
        mvc.perform(get("/api/clientes").param("busca", "111.222.333-44"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nome").value("Ana Paula Ferreira"));
    }
}
