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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EquipamentoServiceTest {

    @Mock
    private EquipamentoRepository equipamentoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private EquipamentoService equipamentoService;

    private Categoria categoria;
    private Equipamento equipamento;

    @BeforeEach
    void prepararDados() {
        categoria = new Categoria("Informática", "Equipamentos de tecnologia");
        ReflectionTestUtils.setField(categoria, "id", 1L);

        equipamento = new Equipamento("PAT-1001", "Notebook Dell", "Notebook para desenvolvimento",
                StatusEquipamento.DISPONIVEL, categoria);
        ReflectionTestUtils.setField(equipamento, "id", 1L);
    }

    @Test
    void deveCadastrarEquipamentoComCategoriaExistente() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(equipamentoRepository.existsByPatrimonioIgnoreCase("PAT-1001")).thenReturn(false);
        when(equipamentoRepository.saveAndFlush(any(Equipamento.class))).thenAnswer(invocacao -> {
            Equipamento novo = invocacao.getArgument(0);
            ReflectionTestUtils.setField(novo, "id", 1L);
            return novo;
        });

        EquipamentoResponse resposta = equipamentoService.cadastrar(new EquipamentoRequest(
                "PAT-1001", "Notebook Dell", "Notebook para desenvolvimento", "disponivel", 1L));

        assertEquals(1L, resposta.id());
        assertEquals(StatusEquipamento.DISPONIVEL, resposta.status());
        assertEquals(1L, resposta.categoria().id());
        assertEquals("Informática", resposta.categoria().nome());
    }

    @Test
    void deveRecusarCadastroQuandoCategoriaNaoExiste() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> equipamentoService.cadastrar(
                new EquipamentoRequest("PAT-2000", "Monitor LG", null, "DISPONIVEL", 99L)));
        verify(equipamentoRepository, never()).saveAndFlush(any());
    }

    @Test
    void deveRecusarCadastroQuandoPatrimonioJaExiste() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(equipamentoRepository.existsByPatrimonioIgnoreCase("PAT-1001")).thenReturn(true);

        assertThrows(RegistroDuplicadoException.class, () -> equipamentoService.cadastrar(
                new EquipamentoRequest("PAT-1001", "Notebook Dell", null, "DISPONIVEL", 1L)));
        verify(equipamentoRepository, never()).saveAndFlush(any());
    }

    @Test
    void deveRecusarCadastroComStatusInvalido() {
        assertThrows(DadosInvalidosException.class, () -> equipamentoService.cadastrar(
                new EquipamentoRequest("PAT-3000", "Projetor Epson", null, "QUEBRADO", 1L)));
        verifyNoInteractions(categoriaRepository, equipamentoRepository);
    }

    @Test
    void deveListarAplicandoFiltrosDeStatusECategoria() {
        when(categoriaRepository.existsById(1L)).thenReturn(true);
        when(equipamentoRepository.findByStatusAndCategoriaIdOrderByIdAsc(StatusEquipamento.DISPONIVEL, 1L))
                .thenReturn(List.of(equipamento));

        List<EquipamentoResponse> resposta = equipamentoService.listar("DISPONIVEL", 1L);

        assertEquals(1, resposta.size());
        assertEquals("PAT-1001", resposta.get(0).patrimonio());
    }

    @Test
    void deveListarTodosQuandoNaoHaFiltros() {
        when(equipamentoRepository.findAllByOrderByIdAsc()).thenReturn(List.of(equipamento));

        assertEquals(1, equipamentoService.listar(null, null).size());
        verify(categoriaRepository, never()).existsById(anyLong());
    }

    @Test
    void deveRecusarFiltroPorCategoriaInexistente() {
        when(categoriaRepository.existsById(50L)).thenReturn(false);

        assertThrows(RecursoNaoEncontradoException.class, () -> equipamentoService.listar(null, 50L));
    }

    @Test
    void deveAlterarStatusDoEquipamento() {
        when(equipamentoRepository.findComCategoriaById(1L)).thenReturn(Optional.of(equipamento));

        EquipamentoResponse resposta = equipamentoService.alterarStatus(1L, new StatusRequest("MANUTENCAO"));

        assertEquals(StatusEquipamento.MANUTENCAO, resposta.status());
        assertEquals(StatusEquipamento.MANUTENCAO, equipamento.getStatus());
    }

    @Test
    void deveInformarQuandoEquipamentoNaoForEncontrado() {
        when(equipamentoRepository.findComCategoriaById(999L)).thenReturn(Optional.empty());

        RecursoNaoEncontradoException excecao = assertThrows(RecursoNaoEncontradoException.class,
                () -> equipamentoService.buscarPorId(999L));
        assertEquals("Equipamento não encontrado", excecao.getMessage());
    }

    @Test
    void deveRemoverEquipamentoExistente() {
        when(equipamentoRepository.existsById(1L)).thenReturn(true);

        equipamentoService.remover(1L);

        verify(equipamentoRepository).deleteById(1L);
    }

    @Test
    void deveRecusarRemocaoDeEquipamentoInexistente() {
        when(equipamentoRepository.existsById(999L)).thenReturn(false);

        assertThrows(RecursoNaoEncontradoException.class, () -> equipamentoService.remover(999L));
        verify(equipamentoRepository, never()).deleteById(anyLong());
    }
}
