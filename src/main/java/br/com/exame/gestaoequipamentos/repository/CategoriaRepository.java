package br.com.exame.gestaoequipamentos.repository;

import br.com.exame.gestaoequipamentos.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    boolean existsByNomeIgnoreCase(String nome);

    List<Categoria> findAllByOrderByNomeAsc();
}
