package br.com.exame.gestaoequipamentos.dto;

import br.com.exame.gestaoequipamentos.entity.Equipamento;
import br.com.exame.gestaoequipamentos.entity.StatusEquipamento;

public record EquipamentoResponse(
        Long id,
        String patrimonio,
        String nome,
        String descricao,
        StatusEquipamento status,
        CategoriaResumoResponse categoria
) {

    public static EquipamentoResponse de(Equipamento equipamento) {
        return new EquipamentoResponse(
                equipamento.getId(),
                equipamento.getPatrimonio(),
                equipamento.getNome(),
                equipamento.getDescricao(),
                equipamento.getStatus(),
                CategoriaResumoResponse.de(equipamento.getCategoria())
        );
    }
}
