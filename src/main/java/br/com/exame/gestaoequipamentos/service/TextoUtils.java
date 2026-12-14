package br.com.exame.gestaoequipamentos.service;

final class TextoUtils {

    private TextoUtils() {
    }

    static String normalizar(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }
}
