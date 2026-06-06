package com.sesiones.web.schedule.dto;

import lombok.Data;

/**
 * DTO auxiliar para mapear una celda del grid.
 */
@Data
public class HorarioGridDTO {

    private String dia;

    /**
     * Cuadro / periodo dentro del día (1..8)
     */
    private Integer periodo;

    private Long subareaId;

    private String grado;

    /**
     * horas fijas por cuadro (45 min)
     */
    private Integer horasPedagogicas;
}

