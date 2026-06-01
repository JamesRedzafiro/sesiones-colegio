package com.sesiones.web.schedule.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sesiones.web.schedule.entity.HorarioPeriodo;

@Repository
public interface HorarioPeriodoRepository extends JpaRepository<HorarioPeriodo, Long> {
    List<HorarioPeriodo> findByAnio(Integer anio);
    HorarioPeriodo findByAnioAndPeriodo(Integer anio, String periodo);
}
