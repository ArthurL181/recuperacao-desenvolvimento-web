package br.com.exame.gestaoequipamentos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record EquipamentoRequest(
        @NotBlank(message = "O patrimônio é obrigatório")
        @Size(max = 50, message = "O patrimônio deve possuir no máximo 50 caracteres")
        String patrimonio,

        @NotBlank(message = "O nome é obrigatório")
        @Size(min = 3, max = 100, message = "O nome deve possuir entre 3 e 100 caracteres")
        String nome,

        @Size(max = 255, message = "A descrição deve possuir no máximo 255 caracteres")
        String descricao,

        @NotBlank(message = "O status é obrigatório")
        String status,

        @NotNull(message = "A categoria é obrigatória")
        @Positive(message = "O identificador da categoria deve ser positivo")
        Long categoriaId
) {
}
