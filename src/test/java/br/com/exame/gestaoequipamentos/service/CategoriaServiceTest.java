package br.com.exame.gestaoequipamentos.service;

import br.com.exame.gestaoequipamentos.dto.CategoriaRequest;
import br.com.exame.gestaoequipamentos.dto.CategoriaResponse;
import br.com.exame.gestaoequipamentos.entity.Categoria;
import br.com.exame.gestaoequipamentos.exception.DadosInvalidosException;
import br.com.exame.gestaoequipamentos.exception.RegistroDuplicadoException;
import br.com.exame.gestaoequipamentos.repository.CategoriaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    @Test
    void deveCadastrarCategoriaQuandoNomeNaoExiste() {
        when(categoriaRepository.existsByNomeIgnoreCase("Informática")).thenReturn(false);
        when(categoriaRepository.saveAndFlush(any(Categoria.class))).thenAnswer(invocacao -> {
            Categoria categoria = invocacao.getArgument(0);
            ReflectionTestUtils.setField(categoria, "id", 1L);
            return categoria;
        });

        CategoriaResponse resposta = categoriaService.cadastrar(
                new CategoriaRequest("  Informática  ", "Equipamentos de tecnologia"));

        assertEquals(1L, resposta.id());
        assertEquals("Informática", resposta.nome());
        assertEquals("Equipamentos de tecnologia", resposta.descricao());
    }

    @Test
    void deveArmazenarDescricaoEmBrancoComoNula() {
        when(categoriaRepository.existsByNomeIgnoreCase("Mobiliário")).thenReturn(false);
        when(categoriaRepository.saveAndFlush(any(Categoria.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        CategoriaResponse resposta = categoriaService.cadastrar(new CategoriaRequest("Mobiliário", "   "));

        assertNull(resposta.descricao());
    }

    @Test
    void deveRecusarCategoriaComNomeDuplicado() {
        when(categoriaRepository.existsByNomeIgnoreCase("Informática")).thenReturn(true);

        assertThrows(RegistroDuplicadoException.class,
                () -> categoriaService.cadastrar(new CategoriaRequest("Informática", null)));
        verify(categoriaRepository, never()).saveAndFlush(any());
    }

    @Test
    void deveRecusarNomeComMenosDeTresCaracteresAposRemocaoDeEspacos() {
        assertThrows(DadosInvalidosException.class,
                () -> categoriaService.cadastrar(new CategoriaRequest("   ab   ", null)));
        verify(categoriaRepository, never()).saveAndFlush(any());
    }
}
