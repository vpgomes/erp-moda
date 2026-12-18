package br.edu.ifsul.erpmoda.service;

import br.edu.ifsul.erpmoda.dto.ClienteRequest;
import br.edu.ifsul.erpmoda.dto.ClienteResponse;
import br.edu.ifsul.erpmoda.entity.Cliente;
import br.edu.ifsul.erpmoda.exception.RecursoNaoEncontradoException;
import br.edu.ifsul.erpmoda.exception.RegraNegocioException;
import br.edu.ifsul.erpmoda.repository.ClienteRepository;
import br.edu.ifsul.erpmoda.repository.VendaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository repository;
    private final VendaRepository vendaRepository;

    public ClienteService(ClienteRepository repository, VendaRepository vendaRepository) {
        this.repository = repository;
        this.vendaRepository = vendaRepository;
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar(String busca) {
        String termo = Documentos.limpar(busca);
        List<Cliente> clientes = termo == null
                ? repository.findAllByOrderByNomeAsc()
                : repository.findByNomeContainingIgnoreCaseOrCpfContainingOrderByNomeAsc(termo, cpfBusca(termo));
        return clientes.stream().map(this::paraResponse).toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse buscar(Long id) {
        return paraResponse(obter(id));
    }

    @Transactional
    public ClienteResponse criar(ClienteRequest req) {
        String cpf = Documentos.somenteDigitos(req.cpf());
        if (repository.existsByCpf(cpf)) {
            throw new RegraNegocioException("Já existe um cliente com o CPF " + cpf);
        }
        Cliente c = new Cliente();
        preencher(c, req, cpf);
        return paraResponse(repository.save(c));
    }

    @Transactional
    public ClienteResponse atualizar(Long id, ClienteRequest req) {
        Cliente c = obter(id);
        String cpf = Documentos.somenteDigitos(req.cpf());
        if (repository.existsByCpfAndIdNot(cpf, id)) {
            throw new RegraNegocioException("Já existe um cliente com o CPF " + cpf);
        }
        preencher(c, req, cpf);
        return paraResponse(c);
    }

    @Transactional
    public void excluir(Long id) {
        Cliente c = obter(id);
        long compras = vendaRepository.countByClienteId(id);
        if (compras > 0) {
            throw new RegraNegocioException("O cliente '" + c.getNome() + "' possui " + compras
                    + " venda(s) registrada(s) e não pode ser excluído");
        }
        repository.delete(c);
    }

    private String cpfBusca(String termo) {
        String digitos = Documentos.somenteDigitos(termo);
        return digitos.isEmpty() ? "#" : digitos;
    }

    Cliente obter(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", id));
    }

    private void preencher(Cliente c, ClienteRequest req, String cpf) {
        c.setNome(req.nome().trim());
        c.setCpf(cpf);
        c.setEmail(Documentos.limpar(req.email()));
        c.setTelefone(Documentos.limpar(req.telefone()));
        c.setCidade(Documentos.limpar(req.cidade()));
    }

    private ClienteResponse paraResponse(Cliente c) {
        return ClienteResponse.de(c, vendaRepository.countByClienteId(c.getId()));
    }
}
