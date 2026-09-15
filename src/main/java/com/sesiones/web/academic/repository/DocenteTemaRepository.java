package com.sesiones.web.academic.repository;

import com.sesiones.web.academic.entity.DocenteTema;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocenteTemaRepository extends JpaRepository<DocenteTema, Long> {
    List<DocenteTema> findByDocenteIdAndSubareaIdAndGradoOrderByNumeroSemanaAsc(Long docenteId, Long subareaId, String grado);
    List<DocenteTema> findByDocenteIdOrderBySubareaIdAscGradoAscNumeroSemanaAsc(Long docenteId);
    Optional<DocenteTema> findByDocenteIdAndSubareaIdAndGradoAndNumeroSemana(Long docenteId, Long subareaId, String grado, Integer numeroSemana);
}
