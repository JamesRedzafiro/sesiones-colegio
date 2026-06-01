package com.sesiones.web.academic.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.sesiones.web.academic.entity.Tema;
import com.sesiones.web.academic.repository.SubareaRepository;
import com.sesiones.web.academic.repository.TemaRepository;

@Service
public class TemaService {

    private final TemaRepository temaRepository;
    private final SubareaRepository subareaRepository;

    public TemaService(TemaRepository temaRepository, SubareaRepository subareaRepository) {
        this.temaRepository = temaRepository;
        this.subareaRepository = subareaRepository;
    }

    public List<Tema> obtenerTodos() {
        return temaRepository.findAll();
    }

    public List<Tema> obtenerPorSubarea(Long subareaId) {
        return temaRepository.findBySubareaId(subareaId);
    }

    public List<Tema> obtenerPorSubareaYSemana(Long subareaId, Integer numeroSemana) {
        return temaRepository.findBySubareaIdAndNumeroSemana(subareaId, numeroSemana);
    }

    public Optional<Tema> obtenerPorId(Long id) {
        return temaRepository.findById(id);
    }

    public Tema crear(Tema tema) {
        return temaRepository.save(tema);
    }

    public Tema actualizar(Long id, Tema temaActualizado) {
        return temaRepository.findById(id).map(tema -> {
            tema.setNumeroSemana(temaActualizado.getNumeroSemana());
            tema.setDescripcion(temaActualizado.getDescripcion());
            tema.setExtra(temaActualizado.getExtra());
            if (temaActualizado.getSubarea() != null) {
                tema.setSubarea(temaActualizado.getSubarea());
            }
            return temaRepository.save(tema);
        }).orElseThrow(() -> new RuntimeException("Tema no encontrado"));
    }

    public void eliminar(Long id) {
        temaRepository.deleteById(id);
    }
}
