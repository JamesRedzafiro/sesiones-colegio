package com.sesiones.web.sessionplan.dto.SesionDTO;

import com.sesiones.web.academic.dto.PropositoDTO;
import com.sesiones.web.sessionplan.dto.momentosDTO.MomentosDTO;
import com.sesiones.web.sessionplan.dto.unidadDTO.DatosDTO;

import lombok.Data;

@Data
public class SesionDTO {

    private String dia;

    private String fecha;

    private DatosDTO datos;

    private PropositoDTO proposito;

    private MomentosDTO momentos;
}