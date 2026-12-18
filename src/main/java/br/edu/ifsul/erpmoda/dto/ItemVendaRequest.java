package br.edu.ifsul.erpmoda.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ItemVendaRequest(
        @NotNull(message = "Informe o produto")
        Long produtoId,

        @NotNull(message = "Informe a quantidade")
        @Min(value = 1, message = "A quantidade mínima é 1")
        Integer quantidade
) {
}
