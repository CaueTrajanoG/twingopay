package br.edu.ifpb.pweb2.twingopay.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.ifpb.pweb2.twingopay.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {
    boolean existsByNomeIgnoreCase(String nome);

    Page<Categoria> findByAtivo(boolean ativo, Pageable pageable);

    List<Categoria> findByAtivoTrueOrderByNomeAsc();
}
