package br.com.exame.gestaoequipamentos.repository;

import br.com.exame.gestaoequipamentos.entity.Equipamento;
import br.com.exame.gestaoequipamentos.entity.StatusEquipamento;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EquipamentoRepository extends JpaRepository<Equipamento, Long> {

    boolean existsByPatrimonioIgnoreCase(String patrimonio);

    @EntityGraph(attributePaths = "categoria")
    Optional<Equipamento> findComCategoriaById(Long id);

    @EntityGraph(attributePaths = "categoria")
    List<Equipamento> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = "categoria")
    List<Equipamento> findByStatusOrderByIdAsc(StatusEquipamento status);

    @EntityGraph(attributePaths = "categoria")
    List<Equipamento> findByCategoriaIdOrderByIdAsc(Long categoriaId);

    @EntityGraph(attributePaths = "categoria")
    List<Equipamento> findByStatusAndCategoriaIdOrderByIdAsc(StatusEquipamento status, Long categoriaId);
}
