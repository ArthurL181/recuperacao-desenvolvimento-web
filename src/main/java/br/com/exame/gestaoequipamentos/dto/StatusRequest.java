package br.com.exame.gestaoequipamentos.dto;

import jakarta.validation.constraints.NotBlank;

public record StatusRequest(
        @NotBlank(message = "O status é obrigatório")
        String status
) {
}
