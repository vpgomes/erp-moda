package br.edu.ifsul.erpmoda.repository;

import br.edu.ifsul.erpmoda.dto.ProdutoRanking;
import br.edu.ifsul.erpmoda.entity.StatusVenda;
import br.edu.ifsul.erpmoda.entity.Venda;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface VendaRepository extends JpaRepository<Venda, Long> {

    long countByClienteId(Long clienteId);

    long countByStatus(StatusVenda status);

    List<Venda> findAllByOrderByDataVendaDescIdDesc();

    List<Venda> findByStatusOrderByDataVendaDescIdDesc(StatusVenda status);

    List<Venda> findByStatusOrderByDataVendaDescIdDesc(StatusVenda status, Pageable pageable);

    @Query("select coalesce(sum(v.valorTotal), 0) from Venda v where v.status = :status")
    BigDecimal somarValorTotal(StatusVenda status);

    @Query("select coalesce(sum(i.quantidade), 0) from ItemVenda i where i.venda.status = :status")
    long somarPecas(StatusVenda status);

    @Query("""
            select new br.edu.ifsul.erpmoda.dto.ProdutoRanking(
                       p.id, p.sku, p.nome, sum(i.quantidade), sum(i.subtotal))
              from ItemVenda i join i.produto p
             where i.venda.status = br.edu.ifsul.erpmoda.entity.StatusVenda.CONCLUIDA
             group by p.id, p.sku, p.nome
             order by sum(i.quantidade) desc
            """)
    List<ProdutoRanking> rankingMaisVendidos(Pageable pageable);
}
