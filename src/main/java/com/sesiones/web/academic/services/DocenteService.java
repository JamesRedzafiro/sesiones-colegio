package com.sesiones.web.academic.services;

import com.sesiones.web.academic.entity.Docente;
import com.sesiones.web.academic.repository.DocenteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DocenteService {

    private final DocenteRepository docenteRepository;

    public List<Docente> obtenerTodos() {
        return docenteRepository.findAllByOrderByNombreAsc();
    }

    public List<Docente> obtenerActivos() {
        return docenteRepository.findByActivoTrueOrderByNombreAsc();
    }

    public Optional<Docente> obtenerPorId(Long id) {
        if (id == null) return Optional.empty();
        return docenteRepository.findById(id);
    }

    public Docente obtenerDocenteActivoDefault() {
        return docenteRepository.findFirstByActivoTrueOrderByIdAsc()
                .orElseGet(() -> {
                    Docente d = new Docente("Prof. James Piñas", "Matemática y Ciencias");
                    return docenteRepository.save(d);
                });
    }

    @Transactional
    public Docente crear(Docente docente) {
        if (docente.getActivo() == null) {
            docente.setActivo(true);
        }
        return docenteRepository.save(docente);
    }

    @Transactional
    public Docente actualizar(Long id, Docente docenteActualizado) {
        Docente d = docenteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Docente no encontrado: " + id));
        d.setNombre(docenteActualizado.getNombre());
        d.setEspecialidad(docenteActualizado.getEspecialidad());
        d.setEmail(docenteActualizado.getEmail());
        if (docenteActualizado.getActivo() != null) {
            d.setActivo(docenteActualizado.getActivo());
        }
        return docenteRepository.save(d);
    }

    @Transactional
    public void cambiarEstado(Long id, boolean activo) {
        Docente d = docenteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Docente no encontrado: " + id));
        d.setActivo(activo);
        docenteRepository.save(d);
    }
}
