package br.com.exame.gestaoequipamentos.exception;

import org.springframework.http.HttpStatus;

public class DadosInvalidosException extends ApiException {

    public DadosInvalidosException(String mensagem) {
        super(HttpStatus.BAD_REQUEST, "Dados inválidos", mensagem);
    }
}
