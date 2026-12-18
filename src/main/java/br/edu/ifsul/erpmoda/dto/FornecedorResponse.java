package br.edu.ifsul.erpmoda.dto;

import br.edu.ifsul.erpmoda.entity.Fornecedor;

public record FornecedorResponse(Long id, String razaoSocial, String cnpj, String email,
                                 String telefone, String cidade, long totalProdutos) {

    public static FornecedorResponse de(Fornecedor f, long totalProdutos) {
        return new FornecedorResponse(f.getId(), f.getRazaoSocial(), f.getCnpj(), f.getEmail(),
                f.getTelefone(), f.getCidade(), totalProdutos);
    }
}
