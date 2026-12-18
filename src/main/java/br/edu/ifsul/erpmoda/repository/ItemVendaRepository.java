package br.edu.ifsul.erpmoda.repository;

import br.edu.ifsul.erpmoda.entity.ItemVenda;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemVendaRepository extends JpaRepository<ItemVenda, Long> {

    boolean existsByProdutoId(Long produtoId);
}
