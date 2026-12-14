package br.com.exame.gestaoequipamentos.exception;

import org.springframework.http.HttpStatus;

public class RegistroDuplicadoException extends ApiException {

    public RegistroDuplicadoException(String mensagem) {
        super(HttpStatus.CONFLICT, "Registro duplicado", mensagem);
    }
}
