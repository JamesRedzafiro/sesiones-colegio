package com.sesiones.web.schedule.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sesiones.web.schedule.entity.HorarioDetalle;

@Repository
public interface HorarioDetalleRepository extends JpaRepository<HorarioDetalle, Long> {
    List<HorarioDetalle> findByHorarioPeriodoId(Long horarioPeriodoId);
    List<HorarioDetalle> findByDocente(String docente);
    List<HorarioDetalle> findByDocenteRefId(Long docenteId);
    List<HorarioDetalle> findByHorarioPeriodoIdAndDocenteRefId(Long horarioPeriodoId, Long docenteId);
    void deleteByHorarioPeriodoIdAndDocenteRefId(Long horarioPeriodoId, Long docenteId);
    List<HorarioDetalle> findBySubareaId(Long subareaId);
    List<HorarioDetalle> findByGrado(String grado);
}
