package br.edu.ifsul.erpmoda.dto;

import br.edu.ifsul.erpmoda.entity.FormaPagamento;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record VendaUpdateRequest(
        @NotNull(message = "Informe a forma de pagamento")
        FormaPagamento formaPagamento,

        @Size(max = 255, message = "A observação deve ter no máximo 255 caracteres")
        String observacao
) {
}
