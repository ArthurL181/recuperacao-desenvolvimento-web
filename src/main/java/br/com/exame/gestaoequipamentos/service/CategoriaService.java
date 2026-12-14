package br.com.exame.gestaoequipamentos.service;

import br.com.exame.gestaoequipamentos.dto.CategoriaRequest;
import br.com.exame.gestaoequipamentos.dto.CategoriaResponse;
import br.com.exame.gestaoequipamentos.entity.Categoria;
import br.com.exame.gestaoequipamentos.exception.DadosInvalidosException;
import br.com.exame.gestaoequipamentos.exception.RegistroDuplicadoException;
import br.com.exame.gestaoequipamentos.repository.CategoriaRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private static final String NOME_DUPLICADO = "Já existe uma categoria cadastrada com o nome informado";

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional
    public CategoriaResponse cadastrar(CategoriaRequest requisicao) {
        String nome = requisicao.nome().trim();
        if (nome.length() < 3) {
            throw new DadosInvalidosException("O nome deve possuir entre 3 e 80 caracteres");
        }
        if (categoriaRepository.existsByNomeIgnoreCase(nome)) {
            throw new RegistroDuplicadoException(NOME_DUPLICADO);
        }

        Categoria categoria = new Categoria(nome, TextoUtils.normalizar(requisicao.descricao()));
        try {
            return CategoriaResponse.de(categoriaRepository.saveAndFlush(categoria));
        } catch (DataIntegrityViolationException excecao) {
            throw new RegistroDuplicadoException(NOME_DUPLICADO);
        }
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return categoriaRepository.findAllByOrderByNomeAsc().stream()
                .map(CategoriaResponse::de)
                .toList();
    }
}
