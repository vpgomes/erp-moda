package br.edu.ifsul.erpmoda.service;

import br.edu.ifsul.erpmoda.dto.ItemVendaRequest;
import br.edu.ifsul.erpmoda.dto.VendaRequest;
import br.edu.ifsul.erpmoda.dto.VendaResponse;
import br.edu.ifsul.erpmoda.dto.VendaUpdateRequest;
import br.edu.ifsul.erpmoda.entity.ItemVenda;
import br.edu.ifsul.erpmoda.entity.Produto;
import br.edu.ifsul.erpmoda.entity.StatusVenda;
import br.edu.ifsul.erpmoda.entity.Venda;
import br.edu.ifsul.erpmoda.exception.RecursoNaoEncontradoException;
import br.edu.ifsul.erpmoda.exception.RegraNegocioException;
import br.edu.ifsul.erpmoda.repository.VendaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class VendaService {

    private final VendaRepository repository;
    private final ClienteService clienteService;
    private final ProdutoService produtoService;

    public VendaService(VendaRepository repository, ClienteService clienteService, ProdutoService produtoService) {
        this.repository = repository;
        this.clienteService = clienteService;
        this.produtoService = produtoService;
    }

    @Transactional(readOnly = true)
    public List<VendaResponse> listar(StatusVenda status) {
        List<Venda> vendas = status == null
                ? repository.findAllByOrderByDataVendaDescIdDesc()
                : repository.findByStatusOrderByDataVendaDescIdDesc(status);
        return vendas.stream().map(VendaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public VendaResponse buscar(Long id) {
        return VendaResponse.de(obter(id));
    }

    @Transactional
    public VendaResponse registrar(VendaRequest req) {
        Venda venda = new Venda();
        venda.setCliente(clienteService.obter(req.clienteId()));
        venda.setFormaPagamento(req.formaPagamento());
        venda.setObservacao(Documentos.limpar(req.observacao()));

        Map<Long, Integer> quantidades = new LinkedHashMap<>();
        for (ItemVendaRequest item : req.itens()) {
            quantidades.merge(item.produtoId(), item.quantidade(), Integer::sum);
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        for (Map.Entry<Long, Integer> e : quantidades.entrySet()) {
            Produto produto = produtoService.obter(e.getKey());
            int qtd = e.getValue();
            if (!Boolean.TRUE.equals(produto.getAtivo())) {
                throw new RegraNegocioException("O produto " + produto.getSku() + " está inativo e não pode ser vendido");
            }
            if (produto.getEstoque() < qtd) {
                throw new RegraNegocioException("Estoque insuficiente para " + produto.getSku() + " ("
                        + produto.getNome() + "): disponível " + produto.getEstoque() + ", solicitado " + qtd);
            }
            produto.setEstoque(produto.getEstoque() - qtd);

            ItemVenda item = new ItemVenda();
            item.setProduto(produto);
            item.setQuantidade(qtd);
            item.setPrecoUnitario(produto.getPrecoVenda());
            item.setSubtotal(produto.getPrecoVenda().multiply(BigDecimal.valueOf(qtd)));
            venda.adicionarItem(item);
            subtotal = subtotal.add(item.getSubtotal());
        }

        BigDecimal desconto = req.desconto() == null ? BigDecimal.ZERO : req.desconto();
        if (desconto.compareTo(subtotal) > 0) {
            throw new RegraNegocioException("O desconto (R$ " + desconto + ") não pode ser maior que o subtotal (R$ "
                    + subtotal + ")");
        }
        venda.setSubtotal(subtotal);
        venda.setDesconto(desconto);
        venda.setValorTotal(subtotal.subtract(desconto));
        return VendaResponse.de(repository.save(venda));
    }

    @Transactional
    public VendaResponse atualizar(Long id, VendaUpdateRequest req) {
        Venda venda = obter(id);
        if (venda.getStatus() == StatusVenda.CANCELADA) {
            throw new RegraNegocioException("Venda #" + id + " está cancelada e não pode ser alterada");
        }
        venda.setFormaPagamento(req.formaPagamento());
        venda.setObservacao(Documentos.limpar(req.observacao()));
        return VendaResponse.de(venda);
    }

    @Transactional
    public VendaResponse cancelar(Long id) {
        Venda venda = obter(id);
        if (venda.getStatus() == StatusVenda.CANCELADA) {
            throw new RegraNegocioException("Venda #" + id + " já está cancelada");
        }
        for (ItemVenda item : venda.getItens()) {
            Produto p = item.getProduto();
            p.setEstoque(p.getEstoque() + item.getQuantidade());
        }
        venda.setStatus(StatusVenda.CANCELADA);
        return VendaResponse.de(venda);
    }

    @Transactional
    public void excluir(Long id) {
        Venda venda = obter(id);
        if (venda.getStatus() != StatusVenda.CANCELADA) {
            throw new RegraNegocioException("Somente vendas canceladas podem ser excluídas. Cancele a venda #" + id
                    + " primeiro.");
        }
        repository.delete(venda);
    }

    private Venda obter(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Venda", id));
    }
}
