package br.edu.ifsul.erpmoda.dto;

import br.edu.ifsul.erpmoda.entity.FormaPagamento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record VendaRequest(
        @NotNull(message = "Informe o cliente")
        Long clienteId,

        @NotNull(message = "Informe a forma de pagamento")
        FormaPagamento formaPagamento,

        @PositiveOrZero(message = "O desconto não pode ser negativo")
        @Digits(integer = 8, fraction = 2, message = "Desconto inválido")
        BigDecimal desconto,

        @Size(max = 255, message = "A observação deve ter no máximo 255 caracteres")
        String observacao,

        @NotEmpty(message = "A venda precisa ter pelo menos um item")
        List<@Valid @NotNull ItemVendaRequest> itens
) {
}
