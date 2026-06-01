package com.sesiones.web.academic.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.sesiones.web.academic.entity.Proposito;
import com.sesiones.web.academic.entity.Subarea;
import com.sesiones.web.academic.services.PropositoService;
import com.sesiones.web.academic.services.SubareaService;

@Controller
@RequestMapping("/propositos")
public class PropositoController {

    private final PropositoService propositoService;
    private final SubareaService subareaService;

    public PropositoController(PropositoService propositoService, SubareaService subareaService) {
        this.propositoService = propositoService;
        this.subareaService = subareaService;
    }

    // Mostrar propósitos de una subárea
    @GetMapping("/subarea/{subareaId}")
    public String listarPropositosPorSubarea(@PathVariable Long subareaId, Model model) {
        Subarea subarea = subareaService.obtenerPorId(subareaId)
                .orElseThrow(() -> new RuntimeException("Subárea no encontrada"));
        List<Proposito> propositos = propositoService.obtenerPorSubarea(subareaId);
        
        model.addAttribute("subarea", subarea);
        model.addAttribute("propositos", propositos);
        return "temarios/propositos-list";
    }

    // Mostrar formulario para crear nuevo propósito
    @GetMapping("/subarea/{subareaId}/nuevo")
    public String formularioNuevoProposito(@PathVariable Long subareaId, Model model) {
        Subarea subarea = subareaService.obtenerPorId(subareaId)
                .orElseThrow(() -> new RuntimeException("Subárea no encontrada"));
        Proposito proposito = new Proposito();
        proposito.setSubarea(subarea);
        
        model.addAttribute("subarea", subarea);
        model.addAttribute("proposito", proposito);
        return "temarios/proposito-form";
    }

    // Crear nuevo propósito
    @PostMapping("/crear")
    public String crearProposito(@ModelAttribute Proposito proposito) {
        propositoService.crear(proposito);
        return "redirect:/propositos/subarea/" + proposito.getSubarea().getId();
    }

    // Mostrar formulario para editar propósito
    @GetMapping("/{id}/editar")
    public String formularioEditarProposito(@PathVariable Long id, Model model) {
        Proposito proposito = propositoService.obtenerPorId(id)
                .orElseThrow(() -> new RuntimeException("Propósito no encontrado"));
        Subarea subarea = proposito.getSubarea();
        
        model.addAttribute("subarea", subarea);
        model.addAttribute("proposito", proposito);
        return "temarios/proposito-form";
    }

    // Actualizar propósito
    @PostMapping("/{id}/actualizar")
    public String actualizarProposito(@PathVariable Long id, @ModelAttribute Proposito proposito) {
        Proposito propositoActual = propositoService.obtenerPorId(id)
                .orElseThrow(() -> new RuntimeException("Propósito no encontrado"));
        Long subareaId = propositoActual.getSubarea().getId();
        
        propositoService.actualizar(id, proposito);
        return "redirect:/propositos/subarea/" + subareaId;
    }

    // Eliminar propósito
    @PostMapping("/{id}/eliminar")
    public String eliminarProposito(@PathVariable Long id) {
        Proposito proposito = propositoService.obtenerPorId(id)
                .orElseThrow(() -> new RuntimeException("Propósito no encontrado"));
        Long subareaId = proposito.getSubarea().getId();
        
        propositoService.eliminar(id);
        return "redirect:/propositos/subarea/" + subareaId;
    }
}
