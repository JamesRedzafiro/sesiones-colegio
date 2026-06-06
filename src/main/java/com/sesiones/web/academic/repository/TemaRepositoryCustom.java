package com.sesiones.web.academic.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

/**
 * Proyección mínima para obtener semanas disponibles desde temarios.
 */
public interface TemaRepositoryCustom extends Repository<com.sesiones.web.academic.entity.Tema, Long> {

    @Query("select distinct t.numeroSemana from Tema t order by t.numeroSemana")
    List<Integer> findDistinctNumeroSemana();

    @Query("select min(t.numeroSemana) from Tema t")
    Integer findMinNumeroSemana();

    @Query("select max(t.numeroSemana) from Tema t")
    Integer findMaxNumeroSemana();

    @Query("select distinct t.numeroSemana from Tema t where t.numeroSemana between :min and :max order by t.numeroSemana")
    List<Integer> findDistinctNumeroSemanaBetween(@Param("min") Integer min, @Param("max") Integer max);
}

