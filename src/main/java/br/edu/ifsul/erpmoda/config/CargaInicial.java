package br.edu.ifsul.erpmoda.config;

import br.edu.ifsul.erpmoda.dto.ItemVendaRequest;
import br.edu.ifsul.erpmoda.dto.VendaRequest;
import br.edu.ifsul.erpmoda.entity.*;
import br.edu.ifsul.erpmoda.repository.*;
import br.edu.ifsul.erpmoda.service.VendaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@ConditionalOnProperty(name = "app.carga-inicial", havingValue = "true", matchIfMissing = true)
public class CargaInicial implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CargaInicial.class);

    private final CategoriaRepository categorias;
    private final FornecedorRepository fornecedores;
    private final ProdutoRepository produtos;
    private final ClienteRepository clientes;
    private final VendaService vendaService;

    public CargaInicial(CategoriaRepository categorias, FornecedorRepository fornecedores, ProdutoRepository produtos,
                        ClienteRepository clientes, VendaService vendaService) {
        this.categorias = categorias;
        this.fornecedores = fornecedores;
        this.produtos = produtos;
        this.clientes = clientes;
        this.vendaService = vendaService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (categorias.count() > 0) {
            return;
        }
        log.info("Banco vazio: carregando dados de exemplo");

        Categoria camisetas = categorias.save(new Categoria("Camisetas", "Básicas, estampadas e oversized"));
        Categoria calcas = categorias.save(new Categoria("Calças", "Jeans, alfaiataria e moletom"));
        Categoria vestidos = categorias.save(new Categoria("Vestidos", "Curtos, midi e longos"));
        Categoria jaquetas = categorias.save(new Categoria("Jaquetas", "Jeans, couro sintético e corta-vento"));
        Categoria acessorios = categorias.save(new Categoria("Acessórios", "Bonés, cintos e bolsas"));

        Fornecedor serra = fornecedores.save(new Fornecedor("Malharia Serra Gaúcha Ltda", "12345678000190",
                "comercial@malhariaserra.com.br", "(54) 3222-1100", "Caxias do Sul"));
        Fornecedor indigo = fornecedores.save(new Fornecedor("Índigo Jeans Confecções", "23456789000101",
                "vendas@indigojeans.com.br", "(11) 3333-4455", "São Paulo"));
        Fornecedor atelie = fornecedores.save(new Fornecedor("Ateliê Pampa Moda Feminina", "34567890000112",
                "contato@ateliepampa.com.br", "(51) 3555-7788", "Porto Alegre"));

        List<Produto> p = List.of(
                produto("CAM-BAS-P-BR", "Camiseta Básica Algodão", Tamanho.P, "Branco", "18.90", "49.90", 32, 8, camisetas, serra),
                produto("CAM-BAS-M-BR", "Camiseta Básica Algodão", Tamanho.M, "Branco", "18.90", "49.90", 40, 8, camisetas, serra),
                produto("CAM-BAS-G-PT", "Camiseta Básica Algodão", Tamanho.G, "Preto", "18.90", "49.90", 6, 8, camisetas, serra),
                produto("CAM-OVS-M-VD", "Camiseta Oversized Estonada", Tamanho.M, "Verde musgo", "29.00", "89.90", 18, 5, camisetas, serra),
                produto("CAL-JSK-38-AZ", "Calça Jeans Skinny", Tamanho.M, "Azul escuro", "62.00", "159.90", 14, 4, calcas, indigo),
                produto("CAL-JRT-G-AZ", "Calça Jeans Reta", Tamanho.G, "Azul médio", "65.00", "169.90", 3, 4, calcas, indigo),
                produto("CAL-ALF-M-BG", "Calça Alfaiataria Wide Leg", Tamanho.M, "Bege", "74.00", "199.90", 9, 3, calcas, atelie),
                produto("VES-MID-P-TR", "Vestido Midi Floral", Tamanho.P, "Terracota", "79.00", "219.90", 7, 3, vestidos, atelie),
                produto("VES-MID-M-TR", "Vestido Midi Floral", Tamanho.M, "Terracota", "79.00", "219.90", 2, 3, vestidos, atelie),
                produto("VES-CRT-PP-PT", "Vestido Curto Canelado", Tamanho.PP, "Preto", "45.00", "129.90", 11, 3, vestidos, atelie),
                produto("JAQ-JNS-M-AZ", "Jaqueta Jeans Clássica", Tamanho.M, "Azul claro", "98.00", "249.90", 8, 2, jaquetas, indigo),
                produto("JAQ-CRT-G-PT", "Jaqueta Corta-vento", Tamanho.G, "Preto", "85.00", "229.90", 5, 2, jaquetas, serra),
                produto("ACE-BON-UN-PT", "Boné Aba Curva Bordado", Tamanho.UNICO, "Preto", "16.00", "59.90", 25, 6, acessorios, serra),
                produto("ACE-CIN-UN-MR", "Cinto Couro Fivela Fosca", Tamanho.UNICO, "Marrom", "22.00", "79.90", 12, 4, acessorios, indigo)
        );
        produtos.saveAll(p);

        Cliente ana = clientes.save(cliente("Ana Paula Ferreira", "11122233344", "ana.ferreira@email.com", "(51) 99811-2233", "Charqueadas", 120));
        Cliente bruno = clientes.save(cliente("Bruno Mendes", "22233344455", "bruno.mendes@email.com", "(51) 99722-3344", "São Jerônimo", 75));
        Cliente carla = clientes.save(cliente("Carla Souza", "33344455566", "carla.souza@email.com", "(51) 99633-4455", "Porto Alegre", 30));
        clientes.save(cliente("Diego Ramos", "44455566677", null, "(51) 99544-5566", "Charqueadas", 5));

        vendaService.registrar(new VendaRequest(ana.getId(), FormaPagamento.PIX, new BigDecimal("10.00"), "Cliente fidelidade",
                List.of(new ItemVendaRequest(p.get(1).getId(), 2), new ItemVendaRequest(p.get(7).getId(), 1))));
        vendaService.registrar(new VendaRequest(bruno.getId(), FormaPagamento.CARTAO_CREDITO, BigDecimal.ZERO, null,
                List.of(new ItemVendaRequest(p.get(4).getId(), 1), new ItemVendaRequest(p.get(12).getId(), 1))));
        vendaService.registrar(new VendaRequest(carla.getId(), FormaPagamento.CARTAO_DEBITO, BigDecimal.ZERO, null,
                List.of(new ItemVendaRequest(p.get(3).getId(), 2), new ItemVendaRequest(p.get(1).getId(), 1),
                        new ItemVendaRequest(p.get(10).getId(), 1))));
        vendaService.registrar(new VendaRequest(ana.getId(), FormaPagamento.DINHEIRO, new BigDecimal("5.00"), null,
                List.of(new ItemVendaRequest(p.get(13).getId(), 1))));
    }

    private Produto produto(String sku, String nome, Tamanho tamanho, String cor, String custo, String venda,
                            int estoque, int minimo, Categoria categoria, Fornecedor fornecedor) {
        Produto p = new Produto();
        p.setSku(sku);
        p.setNome(nome);
        p.setTamanho(tamanho);
        p.setCor(cor);
        p.setPrecoCusto(new BigDecimal(custo));
        p.setPrecoVenda(new BigDecimal(venda));
        p.setEstoque(estoque);
        p.setEstoqueMinimo(minimo);
        p.setAtivo(true);
        p.setCategoria(categoria);
        p.setFornecedor(fornecedor);
        return p;
    }

    private Cliente cliente(String nome, String cpf, String email, String telefone, String cidade, int diasAtras) {
        Cliente c = new Cliente();
        c.setNome(nome);
        c.setCpf(cpf);
        c.setEmail(email);
        c.setTelefone(telefone);
        c.setCidade(cidade);
        c.setDataCadastro(LocalDate.now().minusDays(diasAtras));
        return c;
    }
}
