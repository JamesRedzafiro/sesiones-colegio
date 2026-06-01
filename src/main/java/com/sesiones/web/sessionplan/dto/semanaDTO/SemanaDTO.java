package com.sesiones.web.sessionplan.dto.semanaDTO;

import java.util.List;

import com.sesiones.web.sessionplan.dto.SesionDTO.SesionDTO;

import lombok.Data;

@Data
public class SemanaDTO {

    private Integer numeroSemana;

    private String fechaInicio;

    private String fechaFin;

    private List<SesionDTO> sesiones;

}