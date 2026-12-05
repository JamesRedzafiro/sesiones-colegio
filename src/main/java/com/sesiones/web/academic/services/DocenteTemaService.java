package com.sesiones.web.academic.services;

import com.sesiones.web.academic.entity.Docente;
import com.sesiones.web.academic.entity.DocenteTema;
import com.sesiones.web.academic.entity.Subarea;
import com.sesiones.web.academic.repository.DocenteRepository;
import com.sesiones.web.academic.repository.DocenteTemaRepository;
import com.sesiones.web.academic.repository.SubareaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DocenteTemaService {

    private final DocenteTemaRepository docenteTemaRepository;
    private final DocenteRepository docenteRepository;
    private final SubareaRepository subareaRepository;

    public Optional<DocenteTema> obtenerTemaPersonalizado(Long docenteId, Long subareaId, String grado, Integer numeroSemana) {
        if (docenteId == null || subareaId == null || grado == null || numeroSemana == null) {
            return Optional.empty();
        }
        return docenteTemaRepository.findByDocenteIdAndSubareaIdAndGradoAndNumeroSemana(docenteId, subareaId, grado, numeroSemana);
    }

    public List<DocenteTema> obtenerTemasPorCurso(Long docenteId, Long subareaId, String grado) {
        return docenteTemaRepository.findByDocenteIdAndSubareaIdAndGradoOrderByNumeroSemanaAsc(docenteId, subareaId, grado);
    }

    public List<DocenteTema> obtenerTodosPorDocente(Long docenteId) {
        if (docenteId == null) return List.of();
        return docenteTemaRepository.findByDocenteIdOrderBySubareaIdAscGradoAscNumeroSemanaAsc(docenteId);
    }

    @Transactional
    public DocenteTema guardarTema(Long docenteId, Long subareaId, String grado, Integer numeroSemana, String tema, String acotacion) {
        Docente docente = docenteRepository.findById(docenteId)
                .orElseThrow(() -> new RuntimeException("Docente no encontrado: " + docenteId));
        Subarea subarea = subareaRepository.findById(subareaId)
                .orElseThrow(() -> new RuntimeException("Subárea no encontrada: " + subareaId));

        DocenteTema dt = docenteTemaRepository.findByDocenteIdAndSubareaIdAndGradoAndNumeroSemana(docenteId, subareaId, grado, numeroSemana)
                .orElse(new DocenteTema());

        dt.setDocente(docente);
        dt.setSubarea(subarea);
        dt.setGrado(grado);
        dt.setNumeroSemana(numeroSemana);
        dt.setTema(tema != null ? tema.trim() : "");
        dt.setAcotacion(acotacion != null ? acotacion.trim() : null);

        return docenteTemaRepository.save(dt);
    }

    @Transactional
    public int guardarVariosTemas(Long docenteId, Long subareaId, String grado, Map<Integer, String> temasPorSemana) {
        if (temasPorSemana == null || temasPorSemana.isEmpty()) {
            return 0;
        }
        Docente docente = docenteRepository.findById(docenteId)
                .orElseThrow(() -> new RuntimeException("Docente no encontrado: " + docenteId));
        Subarea subarea = subareaRepository.findById(subareaId)
                .orElseThrow(() -> new RuntimeException("Subárea no encontrada: " + subareaId));

        int guardados = 0;
        for (Map.Entry<Integer, String> entry : temasPorSemana.entrySet()) {
            Integer sem = entry.getKey();
            String nuevoTema = entry.getValue();
            if (sem == null || nuevoTema == null) continue;

            DocenteTema dt = docenteTemaRepository.findByDocenteIdAndSubareaIdAndGradoAndNumeroSemana(docenteId, subareaId, grado, sem)
                    .orElse(new DocenteTema());

            dt.setDocente(docente);
            dt.setSubarea(subarea);
            dt.setGrado(grado);
            dt.setNumeroSemana(sem);
            dt.setTema(nuevoTema.trim());
            docenteTemaRepository.save(dt);
            guardados++;
        }
        return guardados;
    }
}
