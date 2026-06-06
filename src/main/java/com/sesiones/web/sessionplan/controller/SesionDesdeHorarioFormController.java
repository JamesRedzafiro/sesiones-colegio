package com.sesiones.web.sessionplan.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.sesiones.web.schedule.entity.HorarioPeriodo;
import com.sesiones.web.schedule.repository.HorarioPeriodoRepository;
import com.sesiones.web.sessionplan.dto.semanaDTO.TemariosSemanasDisponiblesDTO;
import com.sesiones.web.sessionplan.service.SemanasTemarioService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/horarios")
@RequiredArgsConstructor
public class SesionDesdeHorarioFormController {

    private final HorarioPeriodoRepository horarioPeriodoRepository;
    private final SemanasTemarioService semanasTemarioService;

    @GetMapping("/{periodoId}/generar-sesion")
    public String mostrarFormulario(
            @PathVariable Long periodoId,
            @RequestParam(required = false, defaultValue = "") String docente,
            Model model) {

        HorarioPeriodo periodo = horarioPeriodoRepository.findById(periodoId)
                .orElseThrow(() -> new RuntimeException("Período no encontrado"));

        TemariosSemanasDisponiblesDTO dto = semanasTemarioService.obtenerSemanasDisponibles();

        model.addAttribute("periodo", periodo);
        model.addAttribute("docente", docente);
        model.addAttribute("minSemana", dto.getMinSemana());
        model.addAttribute("maxSemana", dto.getMaxSemana());
        model.addAttribute("semanasDisponibles", dto.getSemanasDisponibles());

        // opcional
        model.addAttribute("fechaInicio", "");
        model.addAttribute("fechaFin", "");

        return "horarios/periodo-generar-sesion";
    }
}

