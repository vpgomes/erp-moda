package br.edu.ifsul.erpmoda.service;

import br.edu.ifsul.erpmoda.dto.AjusteEstoqueRequest;
import br.edu.ifsul.erpmoda.dto.ProdutoRequest;
import br.edu.ifsul.erpmoda.dto.ProdutoResponse;
import br.edu.ifsul.erpmoda.entity.Produto;
import br.edu.ifsul.erpmoda.exception.RecursoNaoEncontradoException;
import br.edu.ifsul.erpmoda.exception.RegraNegocioException;
import br.edu.ifsul.erpmoda.repository.ItemVendaRepository;
import br.edu.ifsul.erpmoda.repository.ProdutoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class ProdutoService {

    private static final Logger log = LoggerFactory.getLogger(ProdutoService.class);

    private final ProdutoRepository repository;
    private final ItemVendaRepository itemVendaRepository;
    private final CategoriaService categoriaService;
    private final FornecedorService fornecedorService;

    public ProdutoService(ProdutoRepository repository, ItemVendaRepository itemVendaRepository,
                          CategoriaService categoriaService, FornecedorService fornecedorService) {
        this.repository = repository;
        this.itemVendaRepository = itemVendaRepository;
        this.categoriaService = categoriaService;
        this.fornecedorService = fornecedorService;
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponse> listar(String busca, Long categoriaId, boolean somenteEstoqueBaixo) {
        return repository.buscar(Documentos.limpar(busca), categoriaId, somenteEstoqueBaixo)
                .stream().map(ProdutoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ProdutoResponse buscar(Long id) {
        return ProdutoResponse.de(obter(id));
    }

    @Transactional
    public ProdutoResponse criar(ProdutoRequest req) {
        String sku = normalizarSku(req.sku());
        if (repository.existsBySkuIgnoreCase(sku)) {
            throw new RegraNegocioException("O SKU " + sku + " já está em uso");
        }
        Produto p = new Produto();
        preencher(p, req, sku);
        p.setEstoque(req.estoque());
        return ProdutoResponse.de(repository.save(p));
    }

    @Transactional
    public ProdutoResponse atualizar(Long id, ProdutoRequest req) {
        Produto p = obter(id);
        String sku = normalizarSku(req.sku());
        if (repository.existsBySkuIgnoreCaseAndIdNot(sku, id)) {
            throw new RegraNegocioException("O SKU " + sku + " já está em uso");
        }
        preencher(p, req, sku);
        return ProdutoResponse.de(p);
    }

    @Transactional
    public ProdutoResponse ajustarEstoque(Long id, AjusteEstoqueRequest req) {
        if (req.quantidade() == 0) {
            throw new RegraNegocioException("A quantidade do ajuste não pode ser zero");
        }
        Produto p = obter(id);
        int novo = p.getEstoque() + req.quantidade();
        if (novo < 0) {
            throw new RegraNegocioException("Estoque insuficiente: o produto " + p.getSku() + " tem "
                    + p.getEstoque() + " unidade(s)");
        }
        p.setEstoque(novo);
        log.info("Ajuste de estoque {} ({}): {} -> {}", p.getSku(), req.motivo(), novo - req.quantidade(), novo);
        return ProdutoResponse.de(p);
    }

    @Transactional
    public void excluir(Long id) {
        Produto p = obter(id);
        if (itemVendaRepository.existsByProdutoId(id)) {
            throw new RegraNegocioException("O produto " + p.getSku()
                    + " já aparece em vendas e não pode ser excluído. Inative-o no cadastro.");
        }
        repository.delete(p);
    }

    Produto obter(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Produto", id));
    }

    private void preencher(Produto p, ProdutoRequest req, String sku) {
        if (req.precoVenda().compareTo(req.precoCusto()) < 0) {
            throw new RegraNegocioException("O preço de venda não pode ser menor que o preço de custo");
        }
        p.setSku(sku);
        p.setNome(req.nome().trim());
        p.setDescricao(Documentos.limpar(req.descricao()));
        p.setTamanho(req.tamanho());
        p.setCor(req.cor().trim());
        p.setPrecoCusto(req.precoCusto());
        p.setPrecoVenda(req.precoVenda());
        p.setEstoqueMinimo(req.estoqueMinimo());
        p.setAtivo(req.ativo() == null || req.ativo());
        p.setCategoria(categoriaService.obter(req.categoriaId()));
        p.setFornecedor(fornecedorService.obter(req.fornecedorId()));
    }

    private String normalizarSku(String sku) {
        return sku.trim().toUpperCase(Locale.ROOT);
    }
}
