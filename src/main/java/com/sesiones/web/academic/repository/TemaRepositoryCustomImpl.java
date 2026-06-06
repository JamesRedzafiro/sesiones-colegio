package com.sesiones.web.academic.repository;

import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Repository
public class TemaRepositoryCustomImpl implements TemaRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @SuppressWarnings("unchecked")
    @Override
    public List<Integer> findDistinctNumeroSemana() {
        return entityManager.createQuery("select distinct t.numeroSemana from Tema t order by t.numeroSemana")
                .getResultList();
    }

    @Override
    public Integer findMinNumeroSemana() {
        Object min = entityManager.createQuery("select min(t.numeroSemana) from Tema t").getSingleResult();
        return min == null ? null : ((Number) min).intValue();
    }

    @Override
    public Integer findMaxNumeroSemana() {
        Object max = entityManager.createQuery("select max(t.numeroSemana) from Tema t").getSingleResult();
        return max == null ? null : ((Number) max).intValue();
    }

    @SuppressWarnings("unchecked")
    @Override
    public List<Integer> findDistinctNumeroSemanaBetween(Integer min, Integer max) {
        if (min == null || max == null) {
            return Collections.emptyList();
        }
        return entityManager.createQuery(
                "select distinct t.numeroSemana from Tema t where t.numeroSemana between :min and :max order by t.numeroSemana")
                .setParameter("min", min)
                .setParameter("max", max)
                .getResultList();
    }
}

