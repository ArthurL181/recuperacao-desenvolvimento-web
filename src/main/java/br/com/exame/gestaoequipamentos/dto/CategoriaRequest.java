package br.com.exame.gestaoequipamentos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(
        @NotBlank(message = "O nome é obrigatório")
        @Size(min = 3, max = 80, message = "O nome deve possuir entre 3 e 80 caracteres")
        String nome,

        @Size(max = 255, message = "A descrição deve possuir no máximo 255 caracteres")
        String descricao
) {
}
