package br.edu.ifsul.erpmoda.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AjusteEstoqueRequest(
        @NotNull(message = "Informe a quantidade")
        Integer quantidade,

        @NotBlank(message = "Informe o motivo do ajuste")
        @Size(max = 120)
        String motivo
) {
}
