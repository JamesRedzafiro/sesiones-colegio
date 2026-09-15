package com.sesiones.web.academic.repository;

import com.sesiones.web.academic.entity.Docente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocenteRepository extends JpaRepository<Docente, Long> {
    List<Docente> findAllByOrderByNombreAsc();
    List<Docente> findByActivoTrueOrderByNombreAsc();
    Optional<Docente> findFirstByActivoTrueOrderByIdAsc();
    Optional<Docente> findByNombreIgnoreCase(String nombre);
}
