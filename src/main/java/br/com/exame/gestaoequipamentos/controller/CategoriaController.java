package br.com.exame.gestaoequipamentos.controller;

import br.com.exame.gestaoequipamentos.dto.CategoriaRequest;
import br.com.exame.gestaoequipamentos.dto.CategoriaResponse;
import br.com.exame.gestaoequipamentos.dto.ErroResponse;
import br.com.exame.gestaoequipamentos.exception.ApiException;
import br.com.exame.gestaoequipamentos.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @PostMapping
    public ResponseEntity<Object> cadastrar(@RequestBody(required = false) @Valid CategoriaRequest requisicao,
                                            BindingResult resultado) {
        if (requisicao == null) {
            return ErroResponse.corpoAusente();
        }
        if (resultado.hasErrors()) {
            return ErroResponse.validacao(resultado);
        }

        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.cadastrar(requisicao));
        } catch (ApiException excecao) {
            return ErroResponse.resposta(excecao);
        }
    }

    @GetMapping
    public ResponseEntity<List<CategoriaResponse>> listar() {
        return ResponseEntity.ok(categoriaService.listar());
    }
}
