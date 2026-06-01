package com.sesiones.web.sessionplan.controller;



import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.sesiones.web.sessionplan.dto.semanaDTO.SemanaDTO;
import com.sesiones.web.sessionplan.service.SesionMockService;

@Controller
public class SesionController {

    private final SesionMockService sesionMockService;

    public SesionController(
            SesionMockService sesionMockService) {

        this.sesionMockService = sesionMockService;
    }

    @GetMapping("/sesion")
    public String verSesion(Model model) {

        SemanaDTO semana = sesionMockService.obtenerSemanaPrueba();

        System.out.println("TIPO = " + semana.getClass());
        System.out.println("SESIONES = " + semana.getSesiones().size());

        model.addAttribute("sesion", semana);

        return "pdf/sesion";
    }
}