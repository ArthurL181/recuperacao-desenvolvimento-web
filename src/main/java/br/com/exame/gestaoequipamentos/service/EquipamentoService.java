package br.com.exame.gestaoequipamentos.service;

import br.com.exame.gestaoequipamentos.dto.EquipamentoRequest;
import br.com.exame.gestaoequipamentos.dto.EquipamentoResponse;
import br.com.exame.gestaoequipamentos.dto.StatusRequest;
import br.com.exame.gestaoequipamentos.entity.Categoria;
import br.com.exame.gestaoequipamentos.entity.Equipamento;
import br.com.exame.gestaoequipamentos.entity.StatusEquipamento;
import br.com.exame.gestaoequipamentos.exception.DadosInvalidosException;
import br.com.exame.gestaoequipamentos.exception.RecursoNaoEncontradoException;
import br.com.exame.gestaoequipamentos.exception.RegistroDuplicadoException;
import br.com.exame.gestaoequipamentos.repository.CategoriaRepository;
import br.com.exame.gestaoequipamentos.repository.EquipamentoRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EquipamentoService {

    private static final String EQUIPAMENTO_NAO_ENCONTRADO = "Equipamento não encontrado";
    private static final String CATEGORIA_NAO_ENCONTRADA = "Categoria não encontrada";
    private static final String PATRIMONIO_DUPLICADO = "Já existe um equipamento cadastrado com o patrimônio informado";

    private final EquipamentoRepository equipamentoRepository;
    private final CategoriaRepository categoriaRepository;

    public EquipamentoService(EquipamentoRepository equipamentoRepository,
                              CategoriaRepository categoriaRepository) {
        this.equipamentoRepository = equipamentoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional
    public EquipamentoResponse cadastrar(EquipamentoRequest requisicao) {
        String patrimonio = requisicao.patrimonio().trim();
        String nome = requisicao.nome().trim();
        if (nome.length() < 3) {
            throw new DadosInvalidosException("O nome deve possuir entre 3 e 100 caracteres");
        }
        StatusEquipamento status = converterStatus(requisicao.status());

        Categoria categoria = categoriaRepository.findById(requisicao.categoriaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(CATEGORIA_NAO_ENCONTRADA));

        if (equipamentoRepository.existsByPatrimonioIgnoreCase(patrimonio)) {
            throw new RegistroDuplicadoException(PATRIMONIO_DUPLICADO);
        }

        Equipamento equipamento = new Equipamento(patrimonio, nome,
                TextoUtils.normalizar(requisicao.descricao()), status, categoria);
        try {
            return EquipamentoResponse.de(equipamentoRepository.saveAndFlush(equipamento));
        } catch (DataIntegrityViolationException excecao) {
            throw new RegistroDuplicadoException(PATRIMONIO_DUPLICADO);
        }
    }

    @Transactional(readOnly = true)
    public List<EquipamentoResponse> listar(String status, Long categoriaId) {
        StatusEquipamento filtroStatus = status == null || status.isBlank() ? null : converterStatus(status);

        if (categoriaId != null && !categoriaRepository.existsById(categoriaId)) {
            throw new RecursoNaoEncontradoException(CATEGORIA_NAO_ENCONTRADA);
        }

        List<Equipamento> equipamentos;
        if (filtroStatus != null && categoriaId != null) {
            equipamentos = equipamentoRepository.findByStatusAndCategoriaIdOrderByIdAsc(filtroStatus, categoriaId);
        } else if (filtroStatus != null) {
            equipamentos = equipamentoRepository.findByStatusOrderByIdAsc(filtroStatus);
        } else if (categoriaId != null) {
            equipamentos = equipamentoRepository.findByCategoriaIdOrderByIdAsc(categoriaId);
        } else {
            equipamentos = equipamentoRepository.findAllByOrderByIdAsc();
        }

        return equipamentos.stream()
                .map(EquipamentoResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public EquipamentoResponse buscarPorId(Long id) {
        return EquipamentoResponse.de(buscarEquipamento(id));
    }

    @Transactional
    public EquipamentoResponse alterarStatus(Long id, StatusRequest requisicao) {
        StatusEquipamento novoStatus = converterStatus(requisicao.status());
        Equipamento equipamento = buscarEquipamento(id);
        equipamento.alterarStatus(novoStatus);
        return EquipamentoResponse.de(equipamento);
    }

    @Transactional
    public void remover(Long id) {
        if (!equipamentoRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException(EQUIPAMENTO_NAO_ENCONTRADO);
        }
        equipamentoRepository.deleteById(id);
    }

    private Equipamento buscarEquipamento(Long id) {
        return equipamentoRepository.findComCategoriaById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(EQUIPAMENTO_NAO_ENCONTRADO));
    }

    private StatusEquipamento converterStatus(String valor) {
        return StatusEquipamento.converter(valor)
                .orElseThrow(() -> new DadosInvalidosException(
                        "Status inválido. Valores aceitos: " + StatusEquipamento.valoresAceitos()));
    }
}
