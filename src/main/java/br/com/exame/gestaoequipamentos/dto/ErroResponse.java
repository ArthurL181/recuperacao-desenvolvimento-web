package br.com.exame.gestaoequipamentos.dto;

import br.com.exame.gestaoequipamentos.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.Comparator;
import java.util.stream.Collectors;

public record ErroResponse(int status, String erro, String mensagem) {

    public static ErroResponse de(HttpStatus status, String erro, String mensagem) {
        return new ErroResponse(status.value(), erro, mensagem);
    }

    public static ResponseEntity<Object> resposta(ApiException excecao) {
        return ResponseEntity.status(excecao.getStatus())
                .body(de(excecao.getStatus(), excecao.getErro(), excecao.getMessage()));
    }

    public static ResponseEntity<Object> validacao(BindingResult resultado) {
        String mensagem = resultado.getFieldErrors().stream()
                .sorted(Comparator.comparing(FieldError::getField))
                .map(FieldError::getDefaultMessage)
                .distinct()
                .collect(Collectors.joining("; "));
        return ResponseEntity.badRequest()
                .body(de(HttpStatus.BAD_REQUEST, "Dados inválidos", mensagem));
    }

    public static ResponseEntity<Object> corpoAusente() {
        return ResponseEntity.badRequest()
                .body(de(HttpStatus.BAD_REQUEST, "Dados inválidos", "O corpo da requisição é obrigatório"));
    }
}
