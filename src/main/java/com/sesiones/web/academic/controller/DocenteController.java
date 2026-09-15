package com.sesiones.web.academic.controller;

import com.sesiones.web.academic.entity.Docente;
import com.sesiones.web.academic.services.DocenteService;
import com.sesiones.web.schedule.entity.HorarioPeriodo;
import com.sesiones.web.schedule.repository.HorarioDetalleRepository;
import com.sesiones.web.schedule.repository.HorarioPeriodoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/docentes")
@RequiredArgsConstructor
public class DocenteController {

    private final DocenteService docenteService;
    private final HorarioPeriodoRepository horarioPeriodoRepository;
    private final HorarioDetalleRepository horarioDetalleRepository;

    @GetMapping
    public String listarDocentes(Model model) {
        List<Docente> docentes = docenteService.obtenerTodos();

        Long periodoId = horarioPeriodoRepository.findAll().stream()
                .findFirst()
                .map(HorarioPeriodo::getId)
                .orElse(2L);

        // Contar clases por docente
        Map<Long, Integer> conteoClases = new HashMap<>();
        for (Docente d : docentes) {
            int total = horarioDetalleRepository.findByDocenteRefId(d.getId()).size();
            conteoClases.put(d.getId(), total);
        }

        model.addAttribute("docentes", docentes);
        model.addAttribute("conteoClases", conteoClases);
        model.addAttribute("periodoId", periodoId);
        model.addAttribute("nuevoDocente", new Docente());

        return "docentes/index";
    }

    @PostMapping("/crear")
    public String crearDocente(@ModelAttribute Docente docente) {
        if (docente.getNombre() != null && !docente.getNombre().isBlank()) {
            docenteService.crear(docente);
        }
        return "redirect:/docentes?creado=true";
    }

    @PostMapping("/{id}/actualizar")
    public String actualizarDocente(@PathVariable Long id, @ModelAttribute Docente docente) {
        docenteService.actualizar(id, docente);
        return "redirect:/docentes?actualizado=true";
    }

    @PostMapping("/{id}/alternar-estado")
    public String alternarEstado(@PathVariable Long id, @RequestParam boolean activo) {
        docenteService.cambiarEstado(id, activo);
        return "redirect:/docentes";
    }
}
