package com.sesiones.web.schedule.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.sesiones.web.academic.entity.Subarea;
import com.sesiones.web.academic.services.SubareaService;
import com.sesiones.web.schedule.dto.HorarioSeleccionDTO;
import com.sesiones.web.schedule.dto.PeriodoGridRequestDTO;
import com.sesiones.web.schedule.entity.HorarioDetalle;
import com.sesiones.web.schedule.entity.HorarioPeriodo;
import com.sesiones.web.schedule.service.HorarioDetalleService;
import com.sesiones.web.schedule.service.HorarioPeriodoService;

@Controller
@RequestMapping("/horarios")
public class HorarioGridController {

    private static final String DOCENTE_DEFAULT = "";

    private final HorarioPeriodoService horarioPeriodoService;
    private final HorarioDetalleService horarioDetalleService;
    private final SubareaService subareaService;

    public HorarioGridController(HorarioPeriodoService horarioPeriodoService,
            HorarioDetalleService horarioDetalleService,
            SubareaService subareaService) {
        this.horarioPeriodoService = horarioPeriodoService;
        this.horarioDetalleService = horarioDetalleService;
        this.subareaService = subareaService;
    }

    @GetMapping("/{periodoId}/grid")
    public String verGrid(@PathVariable Long periodoId, Model model) {
        HorarioPeriodo periodo = horarioPeriodoService.obtenerPorId(periodoId)
                .orElseThrow(() -> new RuntimeException("Período no encontrado"));

        List<HorarioDetalle> existentes = horarioDetalleService.obtenerPorPeriodo(periodoId);

        // Para el template: pasamos estructura 1) listados, 2) selección actual opcional.
        // Usamos un Map simple en la vista construyendo claves dia_periodo -> detalle.
        // Thymeleaf accederá con la sintaxis de map.
        java.util.Map<String, HorarioDetalle> horarioSeleccionado = new java.util.HashMap<>();
        for (HorarioDetalle d : existentes) {
            String key = buildKey(d.getDia(), d.getPeriodo());
            horarioSeleccionado.put(key, d);
        }

        model.addAttribute("periodo", periodo);
        model.addAttribute("dias", new String[] { "Lunes", "Martes", "Miércoles", "Jueves", "Viernes" });
        model.addAttribute("periodosDia", new Integer[] { 1, 2, 3, 4, 5, 6, 7, 8 });
        // Solo subáreas disponibles: deben tener al menos 1 tema.
        List<com.sesiones.web.academic.entity.Subarea> subareasDisponibles = subareaService.obtenerTodas().stream()
                .filter(sa -> sa.getTemas() != null && !sa.getTemas().isEmpty())
                .toList();
        model.addAttribute("subareas", subareasDisponibles);


        model.addAttribute("grados", new String[] {
                "1° Primaria", "2° Primaria", "3° Primaria", "4° Primaria", "5° Primaria", "6° Primaria",
                "1° Secundaria", "2° Secundaria", "3° Secundaria", "4° Secundaria", "5° Secundaria" });

        model.addAttribute("docente", DOCENTE_DEFAULT);
        model.addAttribute("horarioSeleccionado", horarioSeleccionado);

        return "horarios/periodo-grid";
    }

    @PostMapping("/{periodoId}/grid")
    public String guardarGrid(@PathVariable Long periodoId, PeriodoGridRequestDTO request) {
        HorarioPeriodo periodo = horarioPeriodoService.obtenerPorId(periodoId)
                .orElseThrow(() -> new RuntimeException("Período no encontrado"));

        // Limpiamos la grilla existente para volver a persistir según selección.
        List<HorarioDetalle> existentes = horarioDetalleService.obtenerPorPeriodo(periodoId);
        for (HorarioDetalle d : existentes) {
            horarioDetalleService.eliminar(d.getId());
        }

        if (request == null || request.getCeldas() == null) {
            return "redirect:/horarios/" + periodoId;
        }

        List<HorarioDetalle> nuevos = new ArrayList<>();
        for (Map.Entry<String, HorarioSeleccionDTO> entry : request.getCeldas().entrySet()) {
            String key = entry.getKey();
            HorarioSeleccionDTO celda = entry.getValue();
            if (celda == null || celda.getSubareaId() == null) {
                continue; // Libre
            }

            String[] parts = key.split("_");
            if (parts.length != 2) continue;

            String dia = parts[0];
            Integer cuadro;
            try {
                cuadro = Integer.valueOf(parts[1]);
            } catch (NumberFormatException ex) {
                continue;
            }

            Subarea subarea = subareaService.obtenerPorId(celda.getSubareaId())
                    .orElseThrow(() -> new RuntimeException("Subárea no encontrada"));

            HorarioDetalle hd = new HorarioDetalle();
            hd.setHorarioPeriodo(periodo);
            hd.setDocente(request.getDocente());
            hd.setSubarea(subarea);
            hd.setGrado(celda.getGrado());
            hd.setDia(normalizeDia(dia));
            hd.setPeriodo(cuadro);
            hd.setHorasPedagogicas(1);
            nuevos.add(hd);
        }

        for (HorarioDetalle hd : nuevos) {
            horarioDetalleService.crear(hd);
        }

        return "redirect:/horarios/" + periodoId;
    }

    private String buildKey(String dia, Integer periodo) {
        return normalizeDia(dia) + "_" + periodo;
    }

    private String normalizeDia(String dia) {
        if (dia == null) return "";
        // El template usa nombres con tildes, pero los parámetros también deben coincidir.
        // Normalizamos simplemente a la capitalización estándar esperada.
        return dia.trim();
    }
}


