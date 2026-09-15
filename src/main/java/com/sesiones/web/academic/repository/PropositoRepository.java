package com.sesiones.web.academic.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sesiones.web.academic.entity.Proposito;

@Repository
public interface PropositoRepository extends JpaRepository<Proposito, Long> {
    List<Proposito> findBySubareaId(Long subareaId);
    List<Proposito> findByDocenteId(Long docenteId);
    Optional<Proposito> findByDocenteIdAndSubareaId(Long docenteId, Long subareaId);
}
