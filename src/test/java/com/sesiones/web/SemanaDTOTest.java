package com.sesiones.web;

import com.sesiones.web.sessionplan.dto.SesionDTO.SesionDTO;
import com.sesiones.web.sessionplan.dto.semanaDTO.SemanaDTO;
import com.sesiones.web.sessionplan.service.SesionMockService;

public class SemanaDTOTest {

    public static void main(String[] args) {

        SesionMockService sesionMockService = new SesionMockService();

        SemanaDTO semana = sesionMockService.obtenerSemanaPrueba();

        System.out.println(semana);

        for (SesionDTO s : semana.getSesiones()) {
            System.out.println("SESION = " + s);
        }
    }
}