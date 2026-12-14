package br.com.exame.gestaoequipamentos.controller;

import br.com.exame.gestaoequipamentos.dto.EquipamentoRequest;
import br.com.exame.gestaoequipamentos.dto.EquipamentoResponse;
import br.com.exame.gestaoequipamentos.dto.ErroResponse;
import br.com.exame.gestaoequipamentos.dto.StatusRequest;
import br.com.exame.gestaoequipamentos.exception.ApiException;
import br.com.exame.gestaoequipamentos.service.EquipamentoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/equipamentos")
public class EquipamentoController {

    private final EquipamentoService equipamentoService;

    public EquipamentoController(EquipamentoService equipamentoService) {
        this.equipamentoService = equipamentoService;
    }

    @PostMapping
    public ResponseEntity<Object> cadastrar(@RequestBody(required = false) @Valid EquipamentoRequest requisicao,
                                            BindingResult resultado) {
        if (requisicao == null) {
            return ErroResponse.corpoAusente();
        }
        if (resultado.hasErrors()) {
            return ErroResponse.validacao(resultado);
        }

        try {
            EquipamentoResponse resposta = equipamentoService.cadastrar(requisicao);
            URI localizacao = ServletUriComponentsBuilder.fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(resposta.id())
                    .toUri();
            return ResponseEntity.created(localizacao).body(resposta);
        } catch (ApiException excecao) {
            return ErroResponse.resposta(excecao);
        }
    }

    @GetMapping
    public ResponseEntity<Object> listar(@RequestParam(required = false) String status,
                                         @RequestParam(required = false) Long categoriaId) {
        try {
            return ResponseEntity.ok(equipamentoService.listar(status, categoriaId));
        } catch (ApiException excecao) {
            return ErroResponse.resposta(excecao);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> buscarPorId(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(equipamentoService.buscarPorId(id));
        } catch (ApiException excecao) {
            return ErroResponse.resposta(excecao);
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Object> alterarStatus(@PathVariable Long id,
                                                @RequestBody(required = false) @Valid StatusRequest requisicao,
                                                BindingResult resultado) {
        if (requisicao == null) {
            return ErroResponse.corpoAusente();
        }
        if (resultado.hasErrors()) {
            return ErroResponse.validacao(resultado);
        }

        try {
            return ResponseEntity.ok(equipamentoService.alterarStatus(id, requisicao));
        } catch (ApiException excecao) {
            return ErroResponse.resposta(excecao);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> remover(@PathVariable Long id) {
        try {
            equipamentoService.remover(id);
            return ResponseEntity.noContent().build();
        } catch (ApiException excecao) {
            return ErroResponse.resposta(excecao);
        }
    }
}
