package com.sesiones.web.schedule.dto;

import java.util.Map;

import lombok.Data;

/**
 * Request helper para el grid de horario.
 * Se construye desde parámetros del formulario.
 */
@Data
public class PeriodoGridRequestDTO {

    private String docente;

    /**
     * Clave: "<dia>_<periodo>" (ej: "Lunes_2")
     */
    private Map<String, HorarioSeleccionDTO> celdas;
}

