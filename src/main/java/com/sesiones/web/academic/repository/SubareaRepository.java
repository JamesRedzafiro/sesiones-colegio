package com.sesiones.web.academic.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sesiones.web.academic.entity.Subarea;

@Repository
public interface SubareaRepository extends JpaRepository<Subarea, Long> {
    List<Subarea> findByAreaId(Long areaId);
    Optional<Subarea> findByNombreIgnoreCase(String nombre);
}

