package br.edu.ifsul.erpmoda.repository;

import br.edu.ifsul.erpmoda.entity.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    boolean existsBySkuIgnoreCase(String sku);

    boolean existsBySkuIgnoreCaseAndIdNot(String sku, Long id);

    long countByCategoriaId(Long categoriaId);

    long countByFornecedorId(Long fornecedorId);

    @Query("""
            select p from Produto p
              join fetch p.categoria c
              join fetch p.fornecedor f
             where (:texto is null
                    or lower(p.nome) like lower(concat('%', :texto, '%'))
                    or lower(p.sku) like lower(concat('%', :texto, '%'))
                    or lower(p.cor) like lower(concat('%', :texto, '%')))
               and (:categoriaId is null or c.id = :categoriaId)
               and (:somenteEstoqueBaixo = false or p.estoque <= p.estoqueMinimo)
             order by p.nome, p.cor, p.id
            """)
    List<Produto> buscar(@Param("texto") String texto,
                         @Param("categoriaId") Long categoriaId,
                         @Param("somenteEstoqueBaixo") boolean somenteEstoqueBaixo);

    @Query("select p from Produto p join fetch p.categoria join fetch p.fornecedor "
            + "where p.ativo = true and p.estoque <= p.estoqueMinimo order by p.estoque")
    List<Produto> findEstoqueBaixo();

    @Query("select coalesce(sum(p.estoque), 0) from Produto p")
    long somarUnidades();

    @Query("select coalesce(sum(p.estoque * p.precoCusto), 0) from Produto p")
    BigDecimal somarValorEstoqueCusto();
}
