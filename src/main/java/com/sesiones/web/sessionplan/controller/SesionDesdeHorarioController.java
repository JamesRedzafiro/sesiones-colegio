package com.sesiones.web.sessionplan.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.sesiones.web.schedule.entity.HorarioPeriodo;
import com.sesiones.web.schedule.repository.HorarioPeriodoRepository;
import com.sesiones.web.sessionplan.dto.semanaDTO.TemariosSemanasDisponiblesDTO;
import com.sesiones.web.sessionplan.service.SemanasTemarioService;
import com.sesiones.web.sessionplan.service.SesionGeneradorService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/sesion")
@RequiredArgsConstructor
public class SesionDesdeHorarioController {

    private final HorarioPeriodoRepository horarioPeriodoRepository;
    private final SesionGeneradorService sesionGeneradorService;
    private final SemanasTemarioService semanasTemarioService;

    @PostMapping("/desde-horario")
    public String generarDesdeHorario(
            @RequestParam Long periodoId,
            @RequestParam String docente,
            @RequestParam Integer numeroSemana,
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin,
            Model model) {

        HorarioPeriodo periodo = horarioPeriodoRepository.findById(periodoId)
                .orElseThrow(() -> new RuntimeException("Período no encontrado"));

        TemariosSemanasDisponiblesDTO semanas = semanasTemarioService.obtenerSemanasDisponibles();

        // Bloquear si la semana no existe en temarios
        boolean existe = semanasTemarioService.semanaExisteEnTemario(numeroSemana);
        if (!existe) {
            model.addAttribute("periodo", periodo);
            model.addAttribute("docente", docente);
            model.addAttribute("minSemana", semanas.getMinSemana());
            model.addAttribute("maxSemana", semanas.getMaxSemana());
            model.addAttribute("semanasDisponibles", semanas.getSemanasDisponibles());
            model.addAttribute("fechaInicio", fechaInicio);
            model.addAttribute("fechaFin", fechaFin);
            model.addAttribute("error", "Semana " + numeroSemana + " no existe en la base (temarios)." );
            return "horarios/periodo-generar-sesion";
        }

        // Ejecutar generación
        String finalFechaInicio = (fechaInicio == null || fechaInicio.isBlank()) ? "26/05/2026" : fechaInicio;
        String finalFechaFin = (fechaFin == null || fechaFin.isBlank()) ? "31/05/2026" : fechaFin;

        var semanaDTO = sesionGeneradorService.generarSemana(docente, numeroSemana, finalFechaInicio, finalFechaFin);
        model.addAttribute("sesion", semanaDTO);

        return "pdf/sesion";
    }
}

