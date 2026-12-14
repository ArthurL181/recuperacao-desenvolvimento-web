package br.com.exame.gestaoequipamentos.controller;

import br.com.exame.gestaoequipamentos.dto.ErroResponse;
import br.com.exame.gestaoequipamentos.dto.LoginRequest;
import br.com.exame.gestaoequipamentos.exception.ApiException;
import br.com.exame.gestaoequipamentos.service.AutenticacaoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AutenticacaoController {

    private final AutenticacaoService autenticacaoService;

    public AutenticacaoController(AutenticacaoService autenticacaoService) {
        this.autenticacaoService = autenticacaoService;
    }

    @PostMapping("/login")
    public ResponseEntity<Object> login(@RequestBody(required = false) @Valid LoginRequest requisicao,
                                        BindingResult resultado) {
        if (requisicao == null) {
            return ErroResponse.corpoAusente();
        }
        if (resultado.hasErrors()) {
            return ErroResponse.validacao(resultado);
        }

        try {
            return ResponseEntity.ok(autenticacaoService.autenticar(requisicao));
        } catch (ApiException excecao) {
            return ErroResponse.resposta(excecao);
        }
    }
}
