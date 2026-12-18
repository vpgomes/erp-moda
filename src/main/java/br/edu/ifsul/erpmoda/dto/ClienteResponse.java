package br.edu.ifsul.erpmoda.dto;

import br.edu.ifsul.erpmoda.entity.Cliente;

import java.time.LocalDate;

public record ClienteResponse(Long id, String nome, String cpf, String email, String telefone,
                              String cidade, LocalDate dataCadastro, long totalCompras) {

    public static ClienteResponse de(Cliente c, long totalCompras) {
        return new ClienteResponse(c.getId(), c.getNome(), c.getCpf(), c.getEmail(), c.getTelefone(),
                c.getCidade(), c.getDataCadastro(), totalCompras);
    }
}
