package br.edu.ifsul.erpmoda.repository;

import br.edu.ifsul.erpmoda.entity.Fornecedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FornecedorRepository extends JpaRepository<Fornecedor, Long> {

    boolean existsByCnpj(String cnpj);

    boolean existsByCnpjAndIdNot(String cnpj, Long id);

    List<Fornecedor> findAllByOrderByRazaoSocialAsc();
}
