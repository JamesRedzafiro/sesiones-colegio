package com.sesiones.web.academic.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sesiones.web.academic.entity.Area;

@Repository
public interface AreaRepository extends JpaRepository<Area, Long> {
    Area findByNombre(String nombre);
}
