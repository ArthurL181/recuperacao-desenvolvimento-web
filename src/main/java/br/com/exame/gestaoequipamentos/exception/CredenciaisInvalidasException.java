package br.com.exame.gestaoequipamentos.exception;

import org.springframework.http.HttpStatus;

public class CredenciaisInvalidasException extends ApiException {

    public CredenciaisInvalidasException() {
        super(HttpStatus.UNAUTHORIZED, "Não autorizado", "E-mail ou senha inválidos");
    }
}
