package com.sesiones.web.schedule.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.sesiones.web.schedule.entity.HorarioPeriodo;
import com.sesiones.web.schedule.service.HorarioDetalleService;
import com.sesiones.web.schedule.service.HorarioPeriodoService;

@Controller
@RequestMapping("/horarios")
public class HorarioController {

    private final HorarioPeriodoService horarioPeriodoService;
    private final HorarioDetalleService horarioDetalleService;

    public HorarioController(HorarioPeriodoService horarioPeriodoService, HorarioDetalleService horarioDetalleService) {
        this.horarioPeriodoService = horarioPeriodoService;
        this.horarioDetalleService = horarioDetalleService;
    }

    // Mostrar listado de períodos de horario
    @GetMapping
    public String listarHorarios(Model model) {
        List<HorarioPeriodo> horarios = horarioPeriodoService.obtenerTodos();
        model.addAttribute("horarios", horarios);
        model.addAttribute("anioActual", LocalDate.now().getYear());
        return "horarios/index";
    }

    // Mostrar formulario para crear nuevo período
    @GetMapping("/nuevo")
    public String formularioNuevoPeriodo(Model model) {
        model.addAttribute("horarioPeriodo", new HorarioPeriodo());
        return "horarios/periodo-form";
    }

    // Crear nuevo período
    @PostMapping("/crear")
    public String crearPeriodo(@ModelAttribute HorarioPeriodo horarioPeriodo) {
        horarioPeriodoService.crear(horarioPeriodo);
        return "redirect:/horarios";
    }

    // Mostrar detalle de un período con sus detalles
    @GetMapping("/{periodoId}")
    public String detallePeriodo(@PathVariable Long periodoId, Model model) {
        HorarioPeriodo periodo = horarioPeriodoService.obtenerPorId(periodoId)
                .orElseThrow(() -> new RuntimeException("Período no encontrado"));
        
        model.addAttribute("periodo", periodo);
        model.addAttribute("detalles", horarioDetalleService.obtenerPorPeriodo(periodoId));
        model.addAttribute("dias", new String[]{"Lunes", "Martes", "Miércoles", "Jueves", "Viernes"});
        
        return "horarios/periodo-detail";
    }

    // Mostrar formulario para editar período
    @GetMapping("/{periodoId}/editar")
    public String formularioEditarPeriodo(@PathVariable Long periodoId, Model model) {
        HorarioPeriodo periodo = horarioPeriodoService.obtenerPorId(periodoId)
                .orElseThrow(() -> new RuntimeException("Período no encontrado"));
        
        model.addAttribute("horarioPeriodo", periodo);
        return "horarios/periodo-form";
    }

    // Actualizar período
    @PostMapping("/{periodoId}/actualizar")
    public String actualizarPeriodo(@PathVariable Long periodoId, @ModelAttribute HorarioPeriodo horarioPeriodo) {
        horarioPeriodoService.actualizar(periodoId, horarioPeriodo);
        return "redirect:/horarios";
    }

    // Eliminar período
    @PostMapping("/{periodoId}/eliminar")
    public String eliminarPeriodo(@PathVariable Long periodoId) {
        horarioPeriodoService.eliminar(periodoId);
        return "redirect:/horarios";
    }
}
