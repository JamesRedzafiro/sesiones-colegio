package com.sesiones.web.academic.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.sesiones.web.academic.entity.Docente;
import com.sesiones.web.academic.entity.Proposito;
import com.sesiones.web.academic.entity.Subarea;
import com.sesiones.web.academic.repository.PropositoRepository;
import com.sesiones.web.academic.repository.SubareaRepository;
import com.sesiones.web.academic.services.DocenteService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/propositos")
@RequiredArgsConstructor
public class PropositoController {

    private final SubareaRepository subareaRepository;
    private final PropositoRepository propositoRepository;
    private final DocenteService docenteService;

    // Vista principal: Lista y edición rápida de propósitos de todas las subáreas para un docente
    @GetMapping
    public String listarTodosLosPropositos(
            @RequestParam(required = false) Long docenteId,
            Model model) {

        List<Docente> docentes = docenteService.obtenerActivos();
        Docente docenteObj;
        if (docenteId != null) {
            docenteObj = docenteService.obtenerPorId(docenteId)
                    .orElse(docenteService.obtenerDocenteActivoDefault());
        } else {
            docenteObj = docenteService.obtenerDocenteActivoDefault();
        }

        List<Subarea> subareas = subareaRepository.findAll();
        List<Proposito> propositosDocente = propositoRepository.findByDocenteId(docenteObj.getId());

        // Mapear cada subárea con su propósito
        Map<Subarea, Proposito> mapaSubareas = new LinkedHashMap<>();
        for (Subarea subarea : subareas) {
            Proposito p = propositosDocente.stream()
                    .filter(prop -> prop.getSubarea() != null && prop.getSubarea().getId().equals(subarea.getId()))
                    .findFirst()
                    .orElseGet(() -> {
                        // Buscar si existe un propósito base sin docente asignado
                        Proposito base = propositoRepository.findBySubareaId(subarea.getId()).stream().findFirst().orElse(null);
                        Proposito nuevo = new Proposito();
                        nuevo.setDocente(docenteObj);
                        nuevo.setSubarea(subarea);
                        if (base != null) {
                            nuevo.setCompetencia(base.getCompetencia());
                            nuevo.setDesempeno(base.getDesempeno());
                            nuevo.setEnfoque(base.getEnfoque());
                        } else {
                            nuevo.setCompetencia(obtenerCompetenciaDefault(subarea.getNombre()));
                            nuevo.setDesempeno(obtenerDesempenoDefault(subarea.getNombre()));
                            nuevo.setEnfoque(obtenerEnfoqueDefault(subarea.getNombre()));
                        }
                        return nuevo;
                    });
            mapaSubareas.put(subarea, p);
        }

        model.addAttribute("docentes", docentes);
        model.addAttribute("docenteSeleccionado", docenteObj);
        model.addAttribute("docenteId", docenteObj.getId());
        model.addAttribute("mapaSubareas", mapaSubareas);

        return "temarios/propositos-list";
    }

    // Guardado rápido por subárea para el docente activo
    @PostMapping("/guardar-subarea/{subareaId}")
    public String guardarPropositoSubarea(
            @PathVariable Long subareaId,
            @RequestParam(required = false) Long docenteId,
            @RequestParam String competencia,
            @RequestParam String desempeno,
            @RequestParam String enfoque) {

        Docente docenteObj;
        if (docenteId != null) {
            docenteObj = docenteService.obtenerPorId(docenteId)
                    .orElse(docenteService.obtenerDocenteActivoDefault());
        } else {
            docenteObj = docenteService.obtenerDocenteActivoDefault();
        }

        Subarea subarea = subareaRepository.findById(subareaId)
                .orElseThrow(() -> new RuntimeException("Subárea no encontrada: " + subareaId));

        Proposito proposito = propositoRepository.findByDocenteIdAndSubareaId(docenteObj.getId(), subareaId)
                .orElse(new Proposito());

        proposito.setDocente(docenteObj);
        proposito.setSubarea(subarea);
        proposito.setCompetencia(competencia.trim());
        proposito.setDesempeno(desempeno.trim());
        proposito.setEnfoque(enfoque.trim());

        propositoRepository.save(proposito);

        String nombreEncoded = java.net.URLEncoder.encode(subarea.getNombre(), java.nio.charset.StandardCharsets.UTF_8);
        return "redirect:/propositos?docenteId=" + docenteObj.getId() + "&guardado=" + nombreEncoded;
    }

    private String obtenerCompetenciaDefault(String subarea) {
        String sub = subarea.toLowerCase();
        if (sub.contains("algebra") || sub.contains("álgebra")) {
            return "Resuelve problemas de regularidad, equivalencia y cambio.";
        } else if (sub.contains("aritmetica") || sub.contains("aritmética")) {
            return "Resuelve problemas de cantidad.";
        } else if (sub.contains("trigonometria") || sub.contains("trigonometría") || sub.contains("geometria") || sub.contains("geometría")) {
            return "Resuelve problemas de forma, movimiento y localización.";
        } else if (sub.contains("ciencia") || sub.contains("quimica") || sub.contains("química") || sub.contains("fisica") || sub.contains("física")) {
            return "Explica el mundo físico basándose en conocimientos sobre los seres vivos, materia y energía, biodiversidad, Tierra y universo.";
        }
        return "Construye aprendizajes significativos en el área correspondiente.";
    }

    private String obtenerDesempenoDefault(String subarea) {
        String sub = subarea.toLowerCase();
        if (sub.contains("algebra") || sub.contains("álgebra")) {
            return "Traduce datos y condiciones a expresiones algebraicas y gráficas. Usa estrategias heurísticas para determinar incógnitas y simplificar expresiones y polinomios.";
        } else if (sub.contains("aritmetica") || sub.contains("aritmética")) {
            return "Traduce cantidades a expresiones numéricas. Aplica estrategias y procedimientos de estimación y cálculo con números y operaciones fundamentales.";
        } else if (sub.contains("trigonometria") || sub.contains("trigonometría")) {
            return "Modela características geométricas y angulares mediante razones trigonométricas. Emplea estrategias y fórmulas trigonométricas aplicadas al contexto.";
        } else if (sub.contains("geometria") || sub.contains("geometría")) {
            return "Modela objetos con formas geométricas y sus transformaciones. Emplea procedimientos para determinar perímetros, áreas y volúmenes.";
        } else if (sub.contains("quimica") || sub.contains("química")) {
            return "Fundamenta la estructura de la materia, enlaces y reacciones químicas. Analiza los cambios y propiedades en procesos experimentales.";
        } else if (sub.contains("fisica") || sub.contains("física")) {
            return "Aplica conceptos de cinemática, dinámica y energía para predecir y explicar fenómenos físicos del entorno y resolver problemas prácticos.";
        } else if (sub.contains("ciencia")) {
            return "Comprende y usa conocimientos sobre los seres vivos, materia y energía. Evalúa las implicancias del quehacer científico y tecnológico.";
        }
        return "Aplica conocimientos disciplinares para resolver situaciones problemáticas de su contexto escolar y cotidiano.";
    }

    private String obtenerEnfoqueDefault(String subarea) {
        String sub = subarea.toLowerCase();
        if (sub.contains("ciencia") || sub.contains("quimica") || sub.contains("química")) {
            return "Enfoque ambiental / Científico y tecnológico";
        }
        return "Búsqueda de la excelencia / Orientación al bien común";
    }
}
