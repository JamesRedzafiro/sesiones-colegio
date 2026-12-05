package com.sesiones.web.sessionplan.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.sesiones.web.academic.entity.Docente;
import com.sesiones.web.academic.services.DocenteService;
import com.sesiones.web.schedule.entity.HorarioPeriodo;
import com.sesiones.web.schedule.repository.HorarioPeriodoRepository;
import com.sesiones.web.sessionplan.dto.semanaDTO.SemanaDTO;
import com.sesiones.web.sessionplan.service.SesionGeneradorService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class SesionController {

    private final SesionGeneradorService sesionGeneradorService;
    private final HorarioPeriodoRepository horarioPeriodoRepository;
    private final DocenteService docenteService;

    private String logoBase64;
    private String logoRawBase64;

    @jakarta.annotation.PostConstruct
    public void initLogo() {
        try {
            org.springframework.core.io.Resource resource = new org.springframework.core.io.ClassPathResource("static/pdf/img/logo.png");
            if (resource.exists()) {
                byte[] bytes;
                try (java.io.InputStream is = resource.getInputStream()) {
                    bytes = is.readAllBytes();
                }
                this.logoBase64 = "data:image/png;base64," + java.util.Base64.getEncoder().encodeToString(bytes);
                this.logoRawBase64 = java.util.Base64.getMimeEncoder().encodeToString(bytes);
                org.slf4j.LoggerFactory.getLogger(SesionController.class).info("Logo institucional cargado exitosamente: {} bytes", bytes.length);
            } else {
                org.slf4j.LoggerFactory.getLogger(SesionController.class).warn("No se encontró el recurso static/pdf/img/logo.png en el classpath");
            }
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(SesionController.class).warn("No se pudo cargar el logo institucional: {}", e.getMessage());
        }
    }

    @GetMapping("/sesion")
    public String verSesion(
            @RequestParam(required = false) Long docenteId,
            @RequestParam(required = false) String docente,
            @RequestParam(defaultValue = "1") Integer numeroSemana,
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin,
            Model model) {

        List<Docente> docentes = docenteService.obtenerActivos();
        Docente docenteObj;
        if (docenteId != null) {
            docenteObj = docenteService.obtenerPorId(docenteId)
                    .orElse(docenteService.obtenerDocenteActivoDefault());
        } else if (docente != null && !docente.isBlank()) {
            docenteObj = docenteService.obtenerTodos().stream()
                    .filter(d -> d.getNombre().equalsIgnoreCase(docente.trim()))
                    .findFirst()
                    .orElseGet(docenteService::obtenerDocenteActivoDefault);
        } else {
            docenteObj = docenteService.obtenerDocenteActivoDefault();
        }

        SemanaDTO semana = sesionGeneradorService.generarSemana(docenteObj.getId(), docenteObj.getNombre(), numeroSemana, fechaInicio, fechaFin);

        // Semanas del año escolar (1 a 42)
        List<Integer> semanasDisponibles = new ArrayList<>();
        for (int i = 1; i <= 42; i++) {
            semanasDisponibles.add(i);
        }

        // Obtener ID de periodo activo
        Long periodoId = horarioPeriodoRepository.findAll().stream()
                .findFirst()
                .map(HorarioPeriodo::getId)
                .orElse(2L);

        model.addAttribute("sesion", semana);
        model.addAttribute("docentes", docentes);
        model.addAttribute("docenteSeleccionado", docenteObj);
        model.addAttribute("docenteId", docenteObj.getId());
        model.addAttribute("docente", docenteObj.getNombre());
        model.addAttribute("semanasDisponibles", semanasDisponibles);
        model.addAttribute("periodoId", periodoId);
        model.addAttribute("logoBase64", logoBase64);
        model.addAttribute("logoRawBase64", logoRawBase64);

        return "pdf/sesion";
    }
}