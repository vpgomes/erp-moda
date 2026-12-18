package br.edu.ifsul.erpmoda.service;

import br.edu.ifsul.erpmoda.dto.CategoriaRequest;
import br.edu.ifsul.erpmoda.dto.CategoriaResponse;
import br.edu.ifsul.erpmoda.entity.Categoria;
import br.edu.ifsul.erpmoda.exception.RecursoNaoEncontradoException;
import br.edu.ifsul.erpmoda.exception.RegraNegocioException;
import br.edu.ifsul.erpmoda.repository.CategoriaRepository;
import br.edu.ifsul.erpmoda.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository repository;
    private final ProdutoRepository produtoRepository;

    public CategoriaService(CategoriaRepository repository, ProdutoRepository produtoRepository) {
        this.repository = repository;
        this.produtoRepository = produtoRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return repository.findAllByOrderByNomeAsc().stream().map(this::paraResponse).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponse buscar(Long id) {
        return paraResponse(obter(id));
    }

    @Transactional
    public CategoriaResponse criar(CategoriaRequest req) {
        String nome = req.nome().trim();
        if (repository.existsByNomeIgnoreCase(nome)) {
            throw new RegraNegocioException("Já existe uma categoria chamada '" + nome + "'");
        }
        Categoria c = new Categoria(nome, Documentos.limpar(req.descricao()));
        return paraResponse(repository.save(c));
    }

    @Transactional
    public CategoriaResponse atualizar(Long id, CategoriaRequest req) {
        Categoria c = obter(id);
        String nome = req.nome().trim();
        if (repository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new RegraNegocioException("Já existe uma categoria chamada '" + nome + "'");
        }
        c.setNome(nome);
        c.setDescricao(Documentos.limpar(req.descricao()));
        return paraResponse(c);
    }

    @Transactional
    public void excluir(Long id) {
        Categoria c = obter(id);
        long produtos = produtoRepository.countByCategoriaId(id);
        if (produtos > 0) {
            throw new RegraNegocioException("A categoria '" + c.getNome() + "' possui " + produtos
                    + " produto(s) vinculado(s) e não pode ser excluída");
        }
        repository.delete(c);
    }

    Categoria obter(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Categoria", id));
    }

    private CategoriaResponse paraResponse(Categoria c) {
        return CategoriaResponse.de(c, produtoRepository.countByCategoriaId(c.getId()));
    }
}
