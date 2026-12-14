package br.com.exame.gestaoequipamentos.entity;

import java.util.Arrays;
import java.util.Optional;

public enum StatusEquipamento {
    DISPONIVEL,
    EM_USO,
    MANUTENCAO;

    public static Optional<StatusEquipamento> converter(String valor) {
        if (valor == null) {
            return Optional.empty();
        }
        String normalizado = valor.trim().toUpperCase();
        return Arrays.stream(values())
                .filter(status -> status.name().equals(normalizado))
                .findFirst();
    }

    public static String valoresAceitos() {
        return String.join(", ", Arrays.stream(values()).map(Enum::name).toList());
    }
}
