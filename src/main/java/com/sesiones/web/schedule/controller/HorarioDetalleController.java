package com.sesiones.web.schedule.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.sesiones.web.academic.entity.Subarea;
import com.sesiones.web.academic.services.SubareaService;
import com.sesiones.web.schedule.entity.HorarioDetalle;
import com.sesiones.web.schedule.entity.HorarioPeriodo;
import com.sesiones.web.schedule.service.HorarioDetalleService;
import com.sesiones.web.schedule.service.HorarioPeriodoService;

@Controller
@RequestMapping("/horario-detalle")
public class HorarioDetalleController {

    private final HorarioDetalleService horarioDetalleService;
    private final HorarioPeriodoService horarioPeriodoService;
    private final SubareaService subareaService;

    public HorarioDetalleController(
            HorarioDetalleService horarioDetalleService,
            HorarioPeriodoService horarioPeriodoService,
            SubareaService subareaService) {
        this.horarioDetalleService = horarioDetalleService;
        this.horarioPeriodoService = horarioPeriodoService;
        this.subareaService = subareaService;
    }

    // Mostrar formulario para crear nuevo detalle de horario
    @GetMapping("/periodo/{periodoId}/nuevo")
    public String formularioNuevoDetalle(@PathVariable Long periodoId, Model model) {
        HorarioPeriodo periodo = horarioPeriodoService.obtenerPorId(periodoId)
                .orElseThrow(() -> new RuntimeException("Período no encontrado"));
        
        List<Subarea> subareas = subareaService.obtenerTodas();
        
        model.addAttribute("periodo", periodo);
        model.addAttribute("horarioDetalle", new HorarioDetalle());
        model.addAttribute("subareas", subareas);
        model.addAttribute("dias", new String[]{"Lunes", "Martes", "Miércoles", "Jueves", "Viernes"});
        model.addAttribute("grados", new String[]{
            "1° Primaria", "2° Primaria", "3° Primaria", "4° Primaria", "5° Primaria", "6° Primaria",
            "1° Secundaria", "2° Secundaria", "3° Secundaria", "4° Secundaria", "5° Secundaria"
        });
        
        return "horarios/detalle-form";
    }

    // Crear nuevo detalle
    @PostMapping("/crear")
    public String crearDetalle(@ModelAttribute HorarioDetalle horarioDetalle) {
        horarioDetalleService.crear(horarioDetalle);
        return "redirect:/horarios/" + horarioDetalle.getHorarioPeriodo().getId();
    }

    // Mostrar formulario para editar detalle
    @GetMapping("/{detalleId}/editar")
    public String formularioEditarDetalle(@PathVariable Long detalleId, Model model) {
        HorarioDetalle detalle = horarioDetalleService.obtenerPorId(detalleId)
                .orElseThrow(() -> new RuntimeException("Detalle no encontrado"));
        
        List<Subarea> subareas = subareaService.obtenerTodas();
        
        model.addAttribute("periodo", detalle.getHorarioPeriodo());
        model.addAttribute("horarioDetalle", detalle);
        model.addAttribute("subareas", subareas);
        model.addAttribute("dias", new String[]{"Lunes", "Martes", "Miércoles", "Jueves", "Viernes"});
        model.addAttribute("grados", new String[]{
            "1° Primaria", "2° Primaria", "3° Primaria", "4° Primaria", "5° Primaria", "6° Primaria",
            "1° Secundaria", "2° Secundaria", "3° Secundaria", "4° Secundaria", "5° Secundaria"
        });
        
        return "horarios/detalle-form";
    }

    // Actualizar detalle
    @PostMapping("/{detalleId}/actualizar")
    public String actualizarDetalle(@PathVariable Long detalleId, @ModelAttribute HorarioDetalle horarioDetalle) {
        HorarioDetalle detalleActual = horarioDetalleService.obtenerPorId(detalleId)
                .orElseThrow(() -> new RuntimeException("Detalle no encontrado"));
        Long periodoId = detalleActual.getHorarioPeriodo().getId();
        
        horarioDetalleService.actualizar(detalleId, horarioDetalle);
        return "redirect:/horarios/" + periodoId;
    }

    // Eliminar detalle
    @PostMapping("/{detalleId}/eliminar")
    public String eliminarDetalle(@PathVariable Long detalleId) {
        HorarioDetalle detalle = horarioDetalleService.obtenerPorId(detalleId)
                .orElseThrow(() -> new RuntimeException("Detalle no encontrado"));
        Long periodoId = detalle.getHorarioPeriodo().getId();
        
        horarioDetalleService.eliminar(detalleId);
        return "redirect:/horarios/" + periodoId;
    }
}
