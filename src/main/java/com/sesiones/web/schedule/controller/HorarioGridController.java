package com.sesiones.web.schedule.controller;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.sesiones.web.academic.entity.Docente;
import com.sesiones.web.academic.entity.Subarea;
import com.sesiones.web.academic.repository.SubareaRepository;
import com.sesiones.web.academic.services.DocenteService;
import com.sesiones.web.schedule.dto.HorarioSeleccionDTO;
import com.sesiones.web.schedule.dto.PeriodoGridRequestDTO;
import com.sesiones.web.schedule.entity.HorarioDetalle;
import com.sesiones.web.schedule.entity.HorarioPeriodo;
import com.sesiones.web.schedule.repository.HorarioDetalleRepository;
import com.sesiones.web.schedule.repository.HorarioPeriodoRepository;
import com.sesiones.web.schedule.service.HorarioDetalleService;
import com.sesiones.web.schedule.service.HorarioPeriodoService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/horarios")
@RequiredArgsConstructor
public class HorarioGridController {

    private final HorarioPeriodoRepository horarioPeriodoRepository;
    private final HorarioDetalleRepository horarioDetalleRepository;
    private final SubareaRepository subareaRepository;
    private final HorarioPeriodoService horarioPeriodoService;
    private final HorarioDetalleService horarioDetalleService;
    private final DocenteService docenteService;

    @GetMapping("/grid")
    public String verGridDefault(@RequestParam(required = false) Long docenteId) {
        Long periodoId = horarioPeriodoRepository.findAll().stream()
                .findFirst()
                .map(HorarioPeriodo::getId)
                .orElse(2L);
        return "redirect:/horarios/" + periodoId + "/grid" + (docenteId != null ? "?docenteId=" + docenteId : "");
    }

    @GetMapping("/{periodoId}/grid")
    public String verGrid(
            @PathVariable Long periodoId,
            @RequestParam(required = false) Long docenteId,
            Model model) {

        HorarioPeriodo periodo = horarioPeriodoService.obtenerPorId(periodoId)
                .orElseThrow(() -> new RuntimeException("Período no encontrado"));

        List<Docente> docentes = docenteService.obtenerActivos();
        Docente docenteObj;
        if (docenteId != null) {
            docenteObj = docenteService.obtenerPorId(docenteId)
                    .orElse(docenteService.obtenerDocenteActivoDefault());
        } else {
            docenteObj = docenteService.obtenerDocenteActivoDefault();
        }

        // Obtener horario específico del docente seleccionado
        List<HorarioDetalle> existentes = horarioDetalleRepository.findByHorarioPeriodoIdAndDocenteRefId(periodoId, docenteObj.getId());
        if (existentes.isEmpty() && docenteObj.getNombre() != null) {
            existentes = horarioDetalleRepository.findByDocente(docenteObj.getNombre());
        }

        // Mapear cada celda ocupada (día y periodo individual)
        java.util.Map<String, HorarioDetalle> horarioSeleccionado = new java.util.HashMap<>();
        for (HorarioDetalle d : existentes) {
            for (int i = 0; i < d.getHorasPedagogicas(); i++) {
                String key = buildKey(d.getDia(), d.getPeriodo() + i);
                horarioSeleccionado.put(key, d);
            }
        }

        model.addAttribute("periodo", periodo);
        model.addAttribute("dias", new String[] { "Lunes", "Martes", "Miércoles", "Jueves", "Viernes" });
        // Exactamente 8 filas / periodos
        model.addAttribute("periodosDia", new Integer[] { 1, 2, 3, 4, 5, 6, 7, 8 });

        // Todas las subáreas activas
        List<Subarea> subareasDisponibles = subareaRepository.findAll();
        model.addAttribute("subareas", subareasDisponibles);

        // Grados oficiales estrictos
        model.addAttribute("grados", new String[] {
                "5to primaria", "6to primaria", "I nivel", "II nivel", "III nivel"
        });

        model.addAttribute("docentes", docentes);
        model.addAttribute("docenteSeleccionado", docenteObj);
        model.addAttribute("docenteId", docenteObj.getId());
        model.addAttribute("docente", docenteObj.getNombre());
        model.addAttribute("horarioSeleccionado", horarioSeleccionado);

        return "horarios/periodo-grid";
    }

    @PostMapping("/{periodoId}/grid")
    @Transactional
    public String guardarGrid(
            @PathVariable Long periodoId,
            @RequestParam(required = false) Long docenteId,
            @ModelAttribute PeriodoGridRequestDTO request) {

        HorarioPeriodo periodo = horarioPeriodoRepository.findById(periodoId).orElseThrow();
        
        Docente docenteObj;
        if (docenteId != null) {
            docenteObj = docenteService.obtenerPorId(docenteId).orElse(null);
        } else if (request.getDocente() != null && !request.getDocente().isBlank()) {
            docenteObj = docenteService.obtenerTodos().stream()
                    .filter(d -> d.getNombre().equalsIgnoreCase(request.getDocente().trim()))
                    .findFirst()
                    .orElse(null);
        } else {
            docenteObj = docenteService.obtenerDocenteActivoDefault();
        }

        if (docenteObj == null) {
            docenteObj = docenteService.obtenerDocenteActivoDefault();
        }

        // Borrado de registros previos exclusivamente de este docente en este periodo
        horarioDetalleRepository.deleteByHorarioPeriodoIdAndDocenteRefId(periodoId, docenteObj.getId());

        List<String> dias = Arrays.asList("Lunes", "Martes", "Miércoles", "Jueves", "Viernes");

        // Recorrer día por día y agrupar bloques consecutivos de 8 periodos
        for (String dia : dias) {
            HorarioDetalle bloqueActual = null;

            for (int p = 1; p <= 8; p++) {
                String key = dia + "_" + p;
                HorarioSeleccionDTO sel = request.getCeldas() != null ? request.getCeldas().get(key) : null;

                if (sel != null && sel.getSubareaId() != null && sel.getGrado() != null && !sel.getGrado().isBlank()) {
                    // ¿Es continuación del mismo bloque en el mismo día?
                    if (bloqueActual != null &&
                        bloqueActual.getSubarea().getId().equals(sel.getSubareaId()) &&
                        bloqueActual.getGrado().equalsIgnoreCase(sel.getGrado())) {

                        bloqueActual.setHorasPedagogicas(bloqueActual.getHorasPedagogicas() + 1);
                    } else {
                        // Guardar bloque anterior si existe
                        if (bloqueActual != null) {
                            horarioDetalleRepository.save(bloqueActual);
                        }
                        // Inicializar nuevo bloque
                        bloqueActual = new HorarioDetalle();
                        bloqueActual.setHorarioPeriodo(periodo);
                        bloqueActual.setDocente(docenteObj.getNombre());
                        bloqueActual.setDocenteRef(docenteObj);
                        bloqueActual.setDia(dia);
                        bloqueActual.setPeriodo(p);
                        bloqueActual.setHorasPedagogicas(1);
                        bloqueActual.setGrado(sel.getGrado());

                        Subarea sub = subareaRepository.findById(sel.getSubareaId()).orElse(null);
                        bloqueActual.setSubarea(sub);
                    }
                } else {
                    // Celda vacía (Libre). Guardar el bloque acumulado si había uno
                    if (bloqueActual != null) {
                        horarioDetalleRepository.save(bloqueActual);
                        bloqueActual = null;
                    }
                }
            }

            if (bloqueActual != null) {
                horarioDetalleRepository.save(bloqueActual);
            }
        }

        return "redirect:/horarios/" + periodo.getId() + "/grid?docenteId=" + docenteObj.getId() + "&guardado=true";
    }

    private String buildKey(String dia, Integer periodo) {
        return normalizeDia(dia) + "_" + periodo;
    }

    private String normalizeDia(String dia) {
        if (dia == null) return "";
        return dia.trim();
    }
}