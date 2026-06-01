package com.sesiones.web.sessionplan.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sesiones.web.sessionplan.dto.SesionDTO.SesionDTO;
import com.sesiones.web.sessionplan.dto.semanaDTO.SemanaDTO;
import com.sesiones.web.sessionplan.dto.unidadDTO.DatosDTO;

@Service
public class SesionMockService {

    public SemanaDTO obtenerSemanaPrueba() {

        SemanaDTO semana = new SemanaDTO();

        semana.setNumeroSemana(13);
        semana.setFechaInicio("26/05/2026");
        semana.setFechaFin("31/05/2026");

        semana.setSesiones(List.of(
                crearSesion(
                        "Lunes",
                        "26/05/2026",
                        "Álgebra",
                        "1° Secundaria",
                        "Ecuaciones de Primer Grado"),

                crearSesion(
                        "Lunes",
                        "26/05/2026",
                        "Álgebra",
                        "2° Secundaria",
                        "Fracciones Algebraicas"),

                crearSesion(
                        "Lunes",
                        "26/05/2026",
                        "Álgebra",
                        "3° Secundaria",
                        "Polinomios"),

                crearSesion(
                        "Lunes",
                        "26/05/2026",
                        "Álgebra",
                        "4° Secundaria",
                        "Factorización")
        ));

        return semana;
    }

    private SesionDTO crearSesion(
            String dia,
            String fecha,
            String subarea,
            String grado,
            String titulo) {

        DatosDTO datos = new DatosDTO();

        datos.setArea("Matemática");
        datos.setSubarea(subarea);

        datos.setGrado(grado);
        datos.setNivel("Secundaria");

        datos.setBimUnid("II BIM / III Unidad");
        datos.setSemana("13");

        datos.setFecha(fecha);
        datos.setTiempo("90 min");

        datos.setTitulo(titulo);

        datos.setDocente("James Piñas");

        SesionDTO sesion = new SesionDTO();

        sesion.setDia(dia);
        sesion.setFecha(fecha);

        sesion.setDatos(datos);

        return sesion;
    }
}