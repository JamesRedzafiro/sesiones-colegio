package com.sesiones.web.academic.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.sesiones.web.academic.entity.Subarea;
import com.sesiones.web.academic.repository.AreaRepository;
import com.sesiones.web.academic.repository.SubareaRepository;

@Service
public class SubareaService {

    private final SubareaRepository subareaRepository;
    private final AreaRepository areaRepository;

    public SubareaService(SubareaRepository subareaRepository, AreaRepository areaRepository) {
        this.subareaRepository = subareaRepository;
        this.areaRepository = areaRepository;
    }

    public List<Subarea> obtenerTodas() {
        return subareaRepository.findAll();
    }

    public List<Subarea> obtenerPorArea(Long areaId) {
        return subareaRepository.findByAreaId(areaId);
    }

    public Optional<Subarea> obtenerPorId(Long id) {
        return subareaRepository.findById(id);
    }

    public Subarea crear(Subarea subarea) {
        return subareaRepository.save(subarea);
    }

    public Subarea actualizar(Long id, Subarea subareaActualizada) {
        return subareaRepository.findById(id).map(subarea -> {
            subarea.setNombre(subareaActualizada.getNombre());
            if (subareaActualizada.getArea() != null) {
                subarea.setArea(subareaActualizada.getArea());
            }
            return subareaRepository.save(subarea);
        }).orElseThrow(() -> new RuntimeException("Subárea no encontrada"));
    }

    public void eliminar(Long id) {
        subareaRepository.deleteById(id);
    }
}
