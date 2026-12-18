package br.edu.ifsul.erpmoda.dto;

import br.edu.ifsul.erpmoda.entity.Tamanho;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProdutoRequest(
        @NotBlank(message = "O SKU é obrigatório")
        @Size(max = 30, message = "O SKU deve ter no máximo 30 caracteres")
        @Pattern(regexp = "[A-Za-z0-9-]+", message = "O SKU aceita apenas letras, números e hífen")
        String sku,

        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres")
        String nome,

        @Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres")
        String descricao,

        @NotNull(message = "O tamanho é obrigatório")
        Tamanho tamanho,

        @NotBlank(message = "A cor é obrigatória")
        @Size(max = 40, message = "A cor deve ter no máximo 40 caracteres")
        String cor,

        @NotNull(message = "O preço de custo é obrigatório")
        @DecimalMin(value = "0.01", message = "O preço de custo deve ser maior que zero")
        @Digits(integer = 8, fraction = 2, message = "Preço de custo inválido")
        BigDecimal precoCusto,

        @NotNull(message = "O preço de venda é obrigatório")
        @DecimalMin(value = "0.01", message = "O preço de venda deve ser maior que zero")
        @Digits(integer = 8, fraction = 2, message = "Preço de venda inválido")
        BigDecimal precoVenda,

        @NotNull(message = "O estoque é obrigatório")
        @PositiveOrZero(message = "O estoque não pode ser negativo")
        Integer estoque,

        @NotNull(message = "O estoque mínimo é obrigatório")
        @PositiveOrZero(message = "O estoque mínimo não pode ser negativo")
        Integer estoqueMinimo,

        Boolean ativo,

        @NotNull(message = "A categoria é obrigatória")
        Long categoriaId,

        @NotNull(message = "O fornecedor é obrigatório")
        Long fornecedorId
) {
}
