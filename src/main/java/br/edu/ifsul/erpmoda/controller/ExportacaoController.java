package br.edu.ifsul.erpmoda.controller;

import br.edu.ifsul.erpmoda.entity.StatusVenda;
import br.edu.ifsul.erpmoda.service.ExportacaoService;
import br.edu.ifsul.erpmoda.service.ExportacaoService.Formato;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/exportar")
@Tag(name = "Exportação")
public class ExportacaoController {

    private final ExportacaoService service;

    public ExportacaoController(ExportacaoService service) {
        this.service = service;
    }

    @GetMapping("/produtos")
    @Operation(summary = "Exporta o catálogo de produtos (formato=json|xml)")
    public ResponseEntity<byte[]> produtos(@RequestParam(defaultValue = "json") String formato,
                                           @RequestParam(required = false) Long categoriaId,
                                           @RequestParam(defaultValue = "false") boolean estoqueBaixo) {
        Formato f = formato(formato);
        return arquivo("produtos", f, service.produtos(f, categoriaId, estoqueBaixo));
    }

    @GetMapping("/vendas")
    @Operation(summary = "Exporta as vendas com itens (formato=json|xml)")
    public ResponseEntity<byte[]> vendas(@RequestParam(defaultValue = "json") String formato,
                                         @RequestParam(required = false) StatusVenda status) {
        Formato f = formato(formato);
        return arquivo("vendas", f, service.vendas(f, status));
    }

    @GetMapping("/clientes")
    @Operation(summary = "Exporta a carteira de clientes (formato=json|xml)")
    public ResponseEntity<byte[]> clientes(@RequestParam(defaultValue = "json") String formato) {
        Formato f = formato(formato);
        return arquivo("clientes", f, service.clientes(f));
    }

    private Formato formato(String valor) {
        try {
            return Formato.valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new br.edu.ifsul.erpmoda.exception.RequisicaoInvalidaException(
                    "Formato '" + valor + "' não suportado. Use json ou xml.");
        }
    }

    private ResponseEntity<byte[]> arquivo(String nome, Formato formato, byte[] conteudo) {
        String arquivo = nome + "-" + LocalDate.now() + "." + formato.extensao();
        MediaType tipo = formato == Formato.XML
                ? new MediaType("application", "xml", java.nio.charset.StandardCharsets.UTF_8)
                : new MediaType("application", "json", java.nio.charset.StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .contentType(tipo)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(arquivo).build().toString())
                .body(conteudo);
    }
}
