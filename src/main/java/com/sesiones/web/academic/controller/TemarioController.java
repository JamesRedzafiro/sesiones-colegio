package com.sesiones.web.academic.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.sesiones.web.academic.entity.Area;
import com.sesiones.web.academic.entity.Subarea;
import com.sesiones.web.academic.services.AreaService;
import com.sesiones.web.academic.services.SubareaService;

@Controller
@RequestMapping("/temarios")
public class TemarioController {

    private final AreaService areaService;
    private final SubareaService subareaService;

    public TemarioController(AreaService areaService, SubareaService subareaService) {
        this.areaService = areaService;
        this.subareaService = subareaService;
    }

    // Mostrar listado de áreas y subareas
    @GetMapping
    public String listarTemarios(Model model) {
        List<Area> areas = areaService.obtenerTodas();
        model.addAttribute("areas", areas);
        return "temarios/index";
    }

    // Mostrar formulario para crear nueva área
    @GetMapping("/area/nueva")
    public String formularioNuevaArea(Model model) {
        model.addAttribute("area", new Area());
        return "temarios/area-form";
    }

    // Crear nueva área
    @PostMapping("/area/crear")
    public String crearArea(@ModelAttribute Area area) {
        areaService.crear(area);
        return "redirect:/temarios";
    }

    // Mostrar formulario para editar área
    @GetMapping("/area/{id}/editar")
    public String formularioEditarArea(@PathVariable Long id, Model model) {
        Area area = areaService.obtenerPorId(id)
                .orElseThrow(() -> new RuntimeException("Área no encontrada"));
        model.addAttribute("area", area);
        return "temarios/area-form";
    }

    // Actualizar área
    @PostMapping("/area/{id}/actualizar")
    public String actualizarArea(@PathVariable Long id, @ModelAttribute Area area) {
        areaService.actualizar(id, area);
        return "redirect:/temarios";
    }

    // Eliminar área
    @PostMapping("/area/{id}/eliminar")
    public String eliminarArea(@PathVariable Long id) {
        areaService.eliminar(id);
        return "redirect:/temarios";
    }

    // Mostrar detalle de un área con sus subareas
    @GetMapping("/area/{areaId}")
    public String detalleArea(@PathVariable Long areaId, Model model) {
        Area area = areaService.obtenerPorId(areaId)
                .orElseThrow(() -> new RuntimeException("Área no encontrada"));
        List<Subarea> subareas = subareaService.obtenerPorArea(areaId);
        
        model.addAttribute("area", area);
        model.addAttribute("subareas", subareas);
        return "temarios/area-detail";
    }

    // Mostrar formulario para crear nueva subárea
    @GetMapping("/area/{areaId}/subarea/nueva")
    public String formularioNuevaSubarea(@PathVariable Long areaId, Model model) {
        Area area = areaService.obtenerPorId(areaId)
                .orElseThrow(() -> new RuntimeException("Área no encontrada"));
        Subarea subarea = new Subarea();
        subarea.setArea(area);
        
        model.addAttribute("area", area);
        model.addAttribute("subarea", subarea);
        return "temarios/subarea-form";
    }

    // Crear nueva subárea
    @PostMapping("/subarea/crear")
    public String crearSubarea(@ModelAttribute Subarea subarea) {
        subareaService.crear(subarea);
        return "redirect:/temarios/area/" + subarea.getArea().getId();
    }

    // Mostrar formulario para editar subárea
    @GetMapping("/subarea/{id}/editar")
    public String formularioEditarSubarea(@PathVariable Long id, Model model) {
        Subarea subarea = subareaService.obtenerPorId(id)
                .orElseThrow(() -> new RuntimeException("Subárea no encontrada"));
        Area area = subarea.getArea();
        
        model.addAttribute("area", area);
        model.addAttribute("subarea", subarea);
        return "temarios/subarea-form";
    }

    // Actualizar subárea
    @PostMapping("/subarea/{id}/actualizar")
    public String actualizarSubarea(@PathVariable Long id, @ModelAttribute Subarea subarea) {
        Subarea subareaActual = subareaService.obtenerPorId(id)
                .orElseThrow(() -> new RuntimeException("Subárea no encontrada"));
        Long areaId = subareaActual.getArea().getId();
        
        subareaService.actualizar(id, subarea);
        return "redirect:/temarios/area/" + areaId;
    }

    // Eliminar subárea
    @PostMapping("/subarea/{id}/eliminar")
    public String eliminarSubarea(@PathVariable Long id) {
        Subarea subarea = subareaService.obtenerPorId(id)
                .orElseThrow(() -> new RuntimeException("Subárea no encontrada"));
        Long areaId = subarea.getArea().getId();
        
        subareaService.eliminar(id);
        return "redirect:/temarios/area/" + areaId;
    }
}
