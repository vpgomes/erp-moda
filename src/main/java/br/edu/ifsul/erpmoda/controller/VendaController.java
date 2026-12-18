package br.edu.ifsul.erpmoda.controller;

import br.edu.ifsul.erpmoda.dto.VendaRequest;
import br.edu.ifsul.erpmoda.dto.VendaResponse;
import br.edu.ifsul.erpmoda.dto.VendaUpdateRequest;
import br.edu.ifsul.erpmoda.entity.StatusVenda;
import br.edu.ifsul.erpmoda.service.VendaService;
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
@RequestMapping(value = "/api/vendas", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Vendas")
public class VendaController {

    private final VendaService service;

    public VendaController(VendaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista vendas (opcionalmente filtradas por status)")
    public List<VendaResponse> listar(@RequestParam(required = false) StatusVenda status) {
        return service.listar(status);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma venda com seus itens")
    public VendaResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Registra uma venda e baixa o estoque")
    public ResponseEntity<VendaResponse> registrar(@Valid @RequestBody VendaRequest req) {
        VendaResponse venda = service.registrar(req);
        var uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(venda.id()).toUri();
        return ResponseEntity.created(uri).body(venda);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Corrige forma de pagamento/observação")
    public VendaResponse atualizar(@PathVariable Long id, @Valid @RequestBody VendaUpdateRequest req) {
        return service.atualizar(id, req);
    }

    @PatchMapping("/{id}/cancelar")
    @Operation(summary = "Cancela a venda e devolve as peças ao estoque")
    public VendaResponse cancelar(@PathVariable Long id) {
        return service.cancelar(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui uma venda cancelada")
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
