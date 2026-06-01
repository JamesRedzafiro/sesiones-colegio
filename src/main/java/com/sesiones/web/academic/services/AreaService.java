package com.sesiones.web.academic.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.sesiones.web.academic.entity.Area;
import com.sesiones.web.academic.repository.AreaRepository;

@Service
public class AreaService {

    private final AreaRepository areaRepository;

    public AreaService(AreaRepository areaRepository) {
        this.areaRepository = areaRepository;
    }

    public List<Area> obtenerTodas() {
        return areaRepository.findAll();
    }

    public Optional<Area> obtenerPorId(Long id) {
        return areaRepository.findById(id);
    }

    public Area crear(Area area) {
        return areaRepository.save(area);
    }

    public Area actualizar(Long id, Area areaActualizada) {
        return areaRepository.findById(id).map(area -> {
            area.setNombre(areaActualizada.getNombre());
            return areaRepository.save(area);
        }).orElseThrow(() -> new RuntimeException("Área no encontrada"));
    }

    public void eliminar(Long id) {
        areaRepository.deleteById(id);
    }
}
