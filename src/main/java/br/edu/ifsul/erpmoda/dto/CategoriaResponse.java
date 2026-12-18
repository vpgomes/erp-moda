package br.edu.ifsul.erpmoda.dto;

import br.edu.ifsul.erpmoda.entity.Categoria;

public record CategoriaResponse(Long id, String nome, String descricao, long totalProdutos) {

    public static CategoriaResponse de(Categoria c, long totalProdutos) {
        return new CategoriaResponse(c.getId(), c.getNome(), c.getDescricao(), totalProdutos);
    }
}
