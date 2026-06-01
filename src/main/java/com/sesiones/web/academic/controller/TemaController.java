package com.sesiones.web.academic.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.sesiones.web.academic.entity.Subarea;
import com.sesiones.web.academic.entity.Tema;
import com.sesiones.web.academic.services.SubareaService;
import com.sesiones.web.academic.services.TemaService;

@Controller
@RequestMapping("/temas")
public class TemaController {

    private final TemaService temaService;
    private final SubareaService subareaService;

    public TemaController(TemaService temaService, SubareaService subareaService) {
        this.temaService = temaService;
        this.subareaService = subareaService;
    }

    // Mostrar temas de una subárea
    @GetMapping("/subarea/{subareaId}")
    public String listarTemasPorSubarea(@PathVariable Long subareaId, Model model) {
        Subarea subarea = subareaService.obtenerPorId(subareaId)
                .orElseThrow(() -> new RuntimeException("Subárea no encontrada"));
        List<Tema> temas = temaService.obtenerPorSubarea(subareaId);
        
        model.addAttribute("subarea", subarea);
        model.addAttribute("temas", temas);
        return "temarios/temas-list";
    }

    // Mostrar formulario para crear nuevo tema
    @GetMapping("/subarea/{subareaId}/nuevo")
    public String formularioNuevoTema(@PathVariable Long subareaId, Model model) {
        Subarea subarea = subareaService.obtenerPorId(subareaId)
                .orElseThrow(() -> new RuntimeException("Subárea no encontrada"));
        Tema tema = new Tema();
        tema.setSubarea(subarea);
        
        model.addAttribute("subarea", subarea);
        model.addAttribute("tema", tema);
        return "temarios/tema-form";
    }

    // Crear nuevo tema
    @PostMapping("/crear")
    public String crearTema(@ModelAttribute Tema tema) {
        temaService.crear(tema);
        return "redirect:/temas/subarea/" + tema.getSubarea().getId();
    }

    // Mostrar formulario para editar tema
    @GetMapping("/{id}/editar")
    public String formularioEditarTema(@PathVariable Long id, Model model) {
        Tema tema = temaService.obtenerPorId(id)
                .orElseThrow(() -> new RuntimeException("Tema no encontrado"));
        Subarea subarea = tema.getSubarea();
        
        model.addAttribute("subarea", subarea);
        model.addAttribute("tema", tema);
        return "temarios/tema-form";
    }

    // Actualizar tema
    @PostMapping("/{id}/actualizar")
    public String actualizarTema(@PathVariable Long id, @ModelAttribute Tema tema) {
        Tema temaActual = temaService.obtenerPorId(id)
                .orElseThrow(() -> new RuntimeException("Tema no encontrado"));
        Long subareaId = temaActual.getSubarea().getId();
        
        temaService.actualizar(id, tema);
        return "redirect:/temas/subarea/" + subareaId;
    }

    // Eliminar tema
    @PostMapping("/{id}/eliminar")
    public String eliminarTema(@PathVariable Long id) {
        Tema tema = temaService.obtenerPorId(id)
                .orElseThrow(() -> new RuntimeException("Tema no encontrado"));
        Long subareaId = tema.getSubarea().getId();
        
        temaService.eliminar(id);
        return "redirect:/temas/subarea/" + subareaId;
    }
}
