package com.sesiones.web.schedule.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.sesiones.web.schedule.entity.HorarioPeriodo;
import com.sesiones.web.schedule.repository.HorarioPeriodoRepository;

@Service
public class HorarioPeriodoService {

    private final HorarioPeriodoRepository horarioPeriodoRepository;

    public HorarioPeriodoService(HorarioPeriodoRepository horarioPeriodoRepository) {
        this.horarioPeriodoRepository = horarioPeriodoRepository;
    }

    public List<HorarioPeriodo> obtenerTodos() {
        return horarioPeriodoRepository.findAll();
    }

    public List<HorarioPeriodo> obtenerPorAnio(Integer anio) {
        return horarioPeriodoRepository.findByAnio(anio);
    }

    public Optional<HorarioPeriodo> obtenerPorId(Long id) {
        return horarioPeriodoRepository.findById(id);
    }

    public HorarioPeriodo crear(HorarioPeriodo horarioPeriodo) {
        return horarioPeriodoRepository.save(horarioPeriodo);
    }

    public HorarioPeriodo actualizar(Long id, HorarioPeriodo horarioPeriodoActualizado) {
        return horarioPeriodoRepository.findById(id).map(horarioPeriodo -> {
            horarioPeriodo.setAnio(horarioPeriodoActualizado.getAnio());
            horarioPeriodo.setPeriodo(horarioPeriodoActualizado.getPeriodo());
            horarioPeriodo.setFechaInicio(horarioPeriodoActualizado.getFechaInicio());
            horarioPeriodo.setFechaFin(horarioPeriodoActualizado.getFechaFin());
            return horarioPeriodoRepository.save(horarioPeriodo);
        }).orElseThrow(() -> new RuntimeException("Período de horario no encontrado"));
    }

    public void eliminar(Long id) {
        horarioPeriodoRepository.deleteById(id);
    }
}
