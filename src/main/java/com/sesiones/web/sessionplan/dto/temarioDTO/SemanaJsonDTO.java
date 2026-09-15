package com.sesiones.web.sessionplan.dto.temarioDTO;

import lombok.Data;

@Data
public class SemanaJsonDTO {
    private String semana;
    private String bim;
    private String unidad;
    private String fechaInicio;
    private String fechaFin;
    private String tema;
    private String acotacion;
}
