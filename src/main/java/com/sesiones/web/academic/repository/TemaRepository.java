package com.sesiones.web.academic.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sesiones.web.academic.entity.Tema;

@Repository
public interface TemaRepository extends JpaRepository<Tema, Long> {
    List<Tema> findBySubareaId(Long subareaId);
    List<Tema> findBySubareaIdAndNumeroSemana(Long subareaId, Integer numeroSemana);
}
