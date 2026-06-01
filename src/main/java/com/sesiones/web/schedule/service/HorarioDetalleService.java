package com.sesiones.web.schedule.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.sesiones.web.academic.repository.SubareaRepository;
import com.sesiones.web.schedule.entity.HorarioDetalle;
import com.sesiones.web.schedule.repository.HorarioDetalleRepository;
import com.sesiones.web.schedule.repository.HorarioPeriodoRepository;

@Service
public class HorarioDetalleService {

    private final HorarioDetalleRepository horarioDetalleRepository;
    private final HorarioPeriodoRepository horarioPeriodoRepository;
    private final SubareaRepository subareaRepository;

    public HorarioDetalleService(
            HorarioDetalleRepository horarioDetalleRepository,
            HorarioPeriodoRepository horarioPeriodoRepository,
            SubareaRepository subareaRepository) {
        this.horarioDetalleRepository = horarioDetalleRepository;
        this.horarioPeriodoRepository = horarioPeriodoRepository;
        this.subareaRepository = subareaRepository;
    }

    public List<HorarioDetalle> obtenerTodos() {
        return horarioDetalleRepository.findAll();
    }

    public List<HorarioDetalle> obtenerPorPeriodo(Long horarioPeriodoId) {
        return horarioDetalleRepository.findByHorarioPeriodoId(horarioPeriodoId);
    }

    public List<HorarioDetalle> obtenerPorDocente(String docente) {
        return horarioDetalleRepository.findByDocente(docente);
    }

    public List<HorarioDetalle> obtenerPorGrado(String grado) {
        return horarioDetalleRepository.findByGrado(grado);
    }

    public Optional<HorarioDetalle> obtenerPorId(Long id) {
        return horarioDetalleRepository.findById(id);
    }

    public HorarioDetalle crear(HorarioDetalle horarioDetalle) {
        return horarioDetalleRepository.save(horarioDetalle);
    }

    public HorarioDetalle actualizar(Long id, HorarioDetalle horarioDetalleActualizado) {
        return horarioDetalleRepository.findById(id).map(horarioDetalle -> {
            horarioDetalle.setDocente(horarioDetalleActualizado.getDocente());
            horarioDetalle.setSubarea(horarioDetalleActualizado.getSubarea());
            horarioDetalle.setGrado(horarioDetalleActualizado.getGrado());
            horarioDetalle.setDia(horarioDetalleActualizado.getDia());
            horarioDetalle.setPeriodo(horarioDetalleActualizado.getPeriodo());
            horarioDetalle.setHorasPedagogicas(horarioDetalleActualizado.getHorasPedagogicas());
            return horarioDetalleRepository.save(horarioDetalle);
        }).orElseThrow(() -> new RuntimeException("Detalle de horario no encontrado"));
    }

    public void eliminar(Long id) {
        horarioDetalleRepository.deleteById(id);
    }
}
