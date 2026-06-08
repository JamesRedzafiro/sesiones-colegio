package com.sesiones.web.schedule.controller;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.sesiones.web.academic.entity.Subarea;
import com.sesiones.web.academic.repository.SubareaRepository;
import com.sesiones.web.academic.services.SubareaService;
import com.sesiones.web.schedule.dto.HorarioSeleccionDTO;
import com.sesiones.web.schedule.dto.PeriodoGridRequestDTO;
import com.sesiones.web.schedule.entity.HorarioDetalle;
import com.sesiones.web.schedule.entity.HorarioPeriodo;
import com.sesiones.web.schedule.repository.HorarioDetalleRepository;
import com.sesiones.web.schedule.repository.HorarioPeriodoRepository;
import com.sesiones.web.schedule.service.HorarioDetalleService;
import com.sesiones.web.schedule.service.HorarioPeriodoService;

@Controller
@RequestMapping("/horarios")
public class HorarioGridController {

    @Autowired
    private HorarioPeriodoRepository horarioPeriodoRepository;

    @Autowired
    private HorarioDetalleRepository horarioDetalleRepository;

    @Autowired
    private SubareaRepository subareaRepository;
    
    // Cambiado a tu docente por defecto para pruebas rápidas
    private static final String DOCENTE_DEFAULT = "James Piñas"; 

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

        // Al pintar el grid de edición, si una clase dura 2 horas (ej: Lunes 1 y 2), 
        // debemos marcar ambas celdas en la interfaz mapeando de manera consecutiva
        java.util.Map<String, HorarioDetalle> horarioSeleccionado = new java.util.HashMap<>();
        for (HorarioDetalle d : existentes) {
            for (int i = 0; i < d.getHorasPedagogicas(); i++) {
                String key = buildKey(d.getDia(), d.getPeriodo() + i);
                horarioSeleccionado.put(key, d);
            }
        }

        model.addAttribute("periodo", periodo);
        model.addAttribute("dias", new String[] { "Lunes", "Martes", "Miércoles", "Jueves", "Viernes" });
        model.addAttribute("periodosDia", new Integer[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 }); // Sincronizado a 10 periodos
        
        List<com.sesiones.web.academic.entity.Subarea> subareasDisponibles = subareaService.obtenerTodas().stream()
                .filter(sa -> sa.getTemas() != null && !sa.getTemas().isEmpty())
                .toList();
        model.addAttribute("subareas", subareasDisponibles);

        // Corregidos los nombres de los grados para que hagan MATCH exacto con tu V3 curricular de Flyway
        model.addAttribute("grados", new String[] {
                "1ro Secundaria", "2do Secundaria", "3ro Secundaria", "4to Secundaria", "5to Secundaria" });

        model.addAttribute("docente", DOCENTE_DEFAULT);
        model.addAttribute("horarioSeleccionado", horarioSeleccionado);

        return "horarios/periodo-grid";
    }

    @PostMapping("/{periodoId}/grid")
    public String guardarGrid(@PathVariable Long periodoId, @ModelAttribute PeriodoGridRequestDTO request) {
        HorarioPeriodo periodo = horarioPeriodoRepository.findById(periodoId).orElseThrow();
        
        // 1. CORRECCIÓN: Borrado real físico en PostgreSQL usando el repositorio
        List<HorarioDetalle> existentes = horarioDetalleRepository.findByHorarioPeriodoId(periodoId);
        for (HorarioDetalle d : existentes) {
            if (d.getDocente().equals(request.getDocente())) {
                horarioDetalleRepository.delete(d);
            }
        }

        List<String> dias = Arrays.asList("Lunes", "Martes", "Miércoles", "Jueves", "Viernes");
        
        // 2. Recorremos día por día agrupando bloques consecutivos
        for (String dia : dias) {
            HorarioDetalle bloqueActual = null; 
            
            for (int p = 1; p <= 10; p++) { 
                String key = dia + "_" + p;
                HorarioSeleccionDTO sel = request.getCeldas() != null ? request.getCeldas().get(key) : null;
                
                if (sel != null && sel.getSubareaId() != null) {
                    // ¿Es continuación de la clase anterior en el mismo día?
                    if (bloqueActual != null && 
                        bloqueActual.getSubarea().getId().equals(sel.getSubareaId()) &&
                        bloqueActual.getGrado().equals(sel.getGrado())) {
                        
                        // Incrementamos las horas pedagógicas en vez de crear otra fila
                        bloqueActual.setHorasPedagogicas(bloqueActual.getHorasPedagogicas() + 1);
                    } else {
                        // Es un curso o grado diferente. Persistimos el bloque previo terminado
                        if (bloqueActual != null) {
                            horarioDetalleRepository.save(bloqueActual);
                        }
                        // Inicializamos una nueva sesión unificada
                        bloqueActual = new HorarioDetalle();
                        bloqueActual.setHorarioPeriodo(periodo);
                        bloqueActual.setDocente(request.getDocente());
                        bloqueActual.setDia(dia);
                        bloqueActual.setPeriodo(p); 
                        bloqueActual.setHorasPedagogicas(1);
                        bloqueActual.setGrado(sel.getGrado());
                        
                        Subarea sub = subareaRepository.findById(sel.getSubareaId()).orElse(null);
                        bloqueActual.setSubarea(sub);
                    }
                } else {
                    // Celda vacía (recreo o fin de jornada). Guardamos el bloque acumulado y limpiamos
                    if (bloqueActual != null) {
                        horarioDetalleRepository.save(bloqueActual);
                        bloqueActual = null;
                    }
                }
            } // <-- CORRECCIÓN: El bucle de periodos finaliza aquí de forma segura
            
            // 3. Al terminar el día, si quedó un bloque en el acumulador, se guarda fuera del loop de horas
            if (bloqueActual != null) {
                horarioDetalleRepository.save(bloqueActual);
            }
        }

        return "redirect:/horarios/" + periodo.getId();
    }

    private String buildKey(String dia, Integer periodo) {
        return normalizeDia(dia) + "_" + periodo;
    }

    private String normalizeDia(String dia) {
        if (dia == null) return "";
        return dia.trim();
    }
}