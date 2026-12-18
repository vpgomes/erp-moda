package br.edu.ifsul.erpmoda.service;

import br.edu.ifsul.erpmoda.dto.DashboardResponse;
import br.edu.ifsul.erpmoda.dto.ProdutoResponse;
import br.edu.ifsul.erpmoda.dto.VendaResponse;
import br.edu.ifsul.erpmoda.entity.StatusVenda;
import br.edu.ifsul.erpmoda.repository.ClienteRepository;
import br.edu.ifsul.erpmoda.repository.ProdutoRepository;
import br.edu.ifsul.erpmoda.repository.VendaRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class DashboardService {

    private final VendaRepository vendaRepository;
    private final ProdutoRepository produtoRepository;
    private final ClienteRepository clienteRepository;

    public DashboardService(VendaRepository vendaRepository, ProdutoRepository produtoRepository,
                            ClienteRepository clienteRepository) {
        this.vendaRepository = vendaRepository;
        this.produtoRepository = produtoRepository;
        this.clienteRepository = clienteRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse resumo() {
        BigDecimal faturamento = vendaRepository.somarValorTotal(StatusVenda.CONCLUIDA);
        long vendas = vendaRepository.countByStatus(StatusVenda.CONCLUIDA);
        BigDecimal ticket = vendas == 0 ? BigDecimal.ZERO
                : faturamento.divide(BigDecimal.valueOf(vendas), 2, RoundingMode.HALF_UP);

        return new DashboardResponse(
                faturamento,
                vendas,
                ticket,
                vendaRepository.somarPecas(StatusVenda.CONCLUIDA),
                produtoRepository.count(),
                clienteRepository.count(),
                produtoRepository.somarUnidades(),
                produtoRepository.somarValorEstoqueCusto(),
                produtoRepository.findEstoqueBaixo().stream().map(ProdutoResponse::de).toList(),
                vendaRepository.rankingMaisVendidos(PageRequest.of(0, 5)),
                vendaRepository.findByStatusOrderByDataVendaDescIdDesc(StatusVenda.CONCLUIDA, PageRequest.of(0, 6))
                        .stream().map(VendaResponse::de).toList());
    }
}
