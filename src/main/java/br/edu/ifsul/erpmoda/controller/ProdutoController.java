package br.edu.ifsul.erpmoda.controller;

import br.edu.ifsul.erpmoda.dto.AjusteEstoqueRequest;
import br.edu.ifsul.erpmoda.dto.ProdutoRequest;
import br.edu.ifsul.erpmoda.dto.ProdutoResponse;
import br.edu.ifsul.erpmoda.service.ProdutoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping(value = "/api/produtos", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Produtos")
public class ProdutoController {

    private final ProdutoService service;

    public ProdutoController(ProdutoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista produtos")
    public List<ProdutoResponse> listar(@RequestParam(required = false) String busca,
                                        @RequestParam(required = false) Long categoriaId,
                                        @RequestParam(defaultValue = "false") boolean estoqueBaixo) {
        return service.listar(busca, categoriaId, estoqueBaixo);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca pelo id")
    public ProdutoResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Cadastra")
    public ResponseEntity<ProdutoResponse> criar(@Valid @RequestBody ProdutoRequest req) {
        ProdutoResponse criado = service.criar(req);
        var uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(uri).body(criado);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Atualiza")
    public ProdutoResponse atualizar(@PathVariable Long id, @Valid @RequestBody ProdutoRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui")
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }

    @PostMapping(value = "/{id}/estoque", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Ajusta o estoque (entrada positiva, saída negativa)")
    public ProdutoResponse ajustarEstoque(@PathVariable Long id, @Valid @RequestBody AjusteEstoqueRequest req) {
        return service.ajustarEstoque(id, req);
    }
}
