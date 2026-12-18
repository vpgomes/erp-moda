package br.edu.ifsul.erpmoda.service;

import br.edu.ifsul.erpmoda.dto.FornecedorRequest;
import br.edu.ifsul.erpmoda.dto.FornecedorResponse;
import br.edu.ifsul.erpmoda.entity.Fornecedor;
import br.edu.ifsul.erpmoda.exception.RecursoNaoEncontradoException;
import br.edu.ifsul.erpmoda.exception.RegraNegocioException;
import br.edu.ifsul.erpmoda.repository.FornecedorRepository;
import br.edu.ifsul.erpmoda.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FornecedorService {

    private final FornecedorRepository repository;
    private final ProdutoRepository produtoRepository;

    public FornecedorService(FornecedorRepository repository, ProdutoRepository produtoRepository) {
        this.repository = repository;
        this.produtoRepository = produtoRepository;
    }

    @Transactional(readOnly = true)
    public List<FornecedorResponse> listar() {
        return repository.findAllByOrderByRazaoSocialAsc().stream().map(this::paraResponse).toList();
    }

    @Transactional(readOnly = true)
    public FornecedorResponse buscar(Long id) {
        return paraResponse(obter(id));
    }

    @Transactional
    public FornecedorResponse criar(FornecedorRequest req) {
        String cnpj = Documentos.somenteDigitos(req.cnpj());
        if (repository.existsByCnpj(cnpj)) {
            throw new RegraNegocioException("Já existe um fornecedor com o CNPJ " + cnpj);
        }
        Fornecedor f = new Fornecedor();
        preencher(f, req, cnpj);
        return paraResponse(repository.save(f));
    }

    @Transactional
    public FornecedorResponse atualizar(Long id, FornecedorRequest req) {
        Fornecedor f = obter(id);
        String cnpj = Documentos.somenteDigitos(req.cnpj());
        if (repository.existsByCnpjAndIdNot(cnpj, id)) {
            throw new RegraNegocioException("Já existe um fornecedor com o CNPJ " + cnpj);
        }
        preencher(f, req, cnpj);
        return paraResponse(f);
    }

    @Transactional
    public void excluir(Long id) {
        Fornecedor f = obter(id);
        long produtos = produtoRepository.countByFornecedorId(id);
        if (produtos > 0) {
            throw new RegraNegocioException("O fornecedor '" + f.getRazaoSocial() + "' fornece " + produtos
                    + " produto(s) e não pode ser excluído");
        }
        repository.delete(f);
    }

    Fornecedor obter(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Fornecedor", id));
    }

    private void preencher(Fornecedor f, FornecedorRequest req, String cnpj) {
        f.setRazaoSocial(req.razaoSocial().trim());
        f.setCnpj(cnpj);
        f.setEmail(Documentos.limpar(req.email()));
        f.setTelefone(Documentos.limpar(req.telefone()));
        f.setCidade(Documentos.limpar(req.cidade()));
    }

    private FornecedorResponse paraResponse(Fornecedor f) {
        return FornecedorResponse.de(f, produtoRepository.countByFornecedorId(f.getId()));
    }
}
