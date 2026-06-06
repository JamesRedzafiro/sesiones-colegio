package com.sesiones.web.sessionplan.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.sesiones.web.sessionplan.dto.semanaDTO.SemanaDTO;
import com.sesiones.web.sessionplan.service.SesionGeneradorService;

@Controller
public class SesionController {

    
    private final SesionGeneradorService sesionGeneradorService;

    public SesionController(SesionGeneradorService sesionGeneradorService) {
        this.sesionGeneradorService = sesionGeneradorService;
    }

    //  @RequestParam para recibir los datos de generación por URL
    @GetMapping("/sesion")
    public String verSesion(
            @RequestParam(defaultValue = "James Piñas") String docente,
            @RequestParam(defaultValue = "13") Integer numeroSemana,
            @RequestParam(defaultValue = "26/05/2026") String fechaInicio,
            @RequestParam(defaultValue = "31/05/2026") String fechaFin,
            Model model) {

        // Ejecutamos la lógica real conectada a la base de datos
        SemanaDTO semana = sesionGeneradorService.generarSemana(docente, numeroSemana, fechaInicio, fechaFin);

        // Mantenemos tus logs para que sigas viendo el tamaño en consola
        System.out.println("TIPO = " + semana.getClass());
        System.out.println("SESIONES = " + semana.getSesiones().size());

        model.addAttribute("sesion", semana);

        return "pdf/sesion";
    }
}