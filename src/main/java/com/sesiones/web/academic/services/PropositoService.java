package com.sesiones.web.academic.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.sesiones.web.academic.entity.Proposito;
import com.sesiones.web.academic.repository.PropositoRepository;
import com.sesiones.web.academic.repository.SubareaRepository;

@Service
public class PropositoService {

    private final PropositoRepository propositoRepository;
    private final SubareaRepository subareaRepository;

    public PropositoService(PropositoRepository propositoRepository, SubareaRepository subareaRepository) {
        this.propositoRepository = propositoRepository;
        this.subareaRepository = subareaRepository;
    }

    public List<Proposito> obtenerTodos() {
        return propositoRepository.findAll();
    }

    public List<Proposito> obtenerPorSubarea(Long subareaId) {
        return propositoRepository.findBySubareaId(subareaId);
    }

    public Optional<Proposito> obtenerPorId(Long id) {
        return propositoRepository.findById(id);
    }

    public Proposito crear(Proposito proposito) {
        return propositoRepository.save(proposito);
    }

    public Proposito actualizar(Long id, Proposito propositoActualizado) {
        return propositoRepository.findById(id).map(proposito -> {
            proposito.setCompetencia(propositoActualizado.getCompetencia());
            proposito.setDesempeno(propositoActualizado.getDesempeno());
            proposito.setEnfoque(propositoActualizado.getEnfoque());
            if (propositoActualizado.getSubarea() != null) {
                proposito.setSubarea(propositoActualizado.getSubarea());
            }
            return propositoRepository.save(proposito);
        }).orElseThrow(() -> new RuntimeException("Propósito no encontrado"));
    }

    public void eliminar(Long id) {
        propositoRepository.deleteById(id);
    }
}
