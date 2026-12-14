package br.com.exame.gestaoequipamentos.dto;

import br.com.exame.gestaoequipamentos.entity.Categoria;

public record CategoriaResumoResponse(Long id, String nome) {

    public static CategoriaResumoResponse de(Categoria categoria) {
        return new CategoriaResumoResponse(categoria.getId(), categoria.getNome());
    }
}
