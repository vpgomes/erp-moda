package br.edu.ifsul.erpmoda.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record FornecedorRequest(
        @NotBlank(message = "A razão social é obrigatória")
        @Size(max = 120, message = "A razão social deve ter no máximo 120 caracteres")
        String razaoSocial,

        @NotBlank(message = "O CNPJ é obrigatório")
        @Pattern(regexp = "\\d{2}\\.?\\d{3}\\.?\\d{3}/?\\d{4}-?\\d{2}", message = "CNPJ inválido (use 14 dígitos)")
        String cnpj,

        @Email(message = "E-mail inválido")
        @Size(max = 120)
        String email,

        @Size(max = 20, message = "O telefone deve ter no máximo 20 caracteres")
        String telefone,

        @Size(max = 80, message = "A cidade deve ter no máximo 80 caracteres")
        String cidade
) {
}
