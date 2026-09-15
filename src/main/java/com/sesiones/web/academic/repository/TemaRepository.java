package com.sesiones.web.academic.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sesiones.web.academic.entity.Tema;

@Repository
public interface TemaRepository extends JpaRepository<Tema, Long> {
}
