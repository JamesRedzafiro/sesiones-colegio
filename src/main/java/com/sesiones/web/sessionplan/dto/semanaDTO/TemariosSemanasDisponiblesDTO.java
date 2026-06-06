package com.sesiones.web.sessionplan.dto.semanaDTO;

import java.util.List;

import lombok.Data;

@Data
public class TemariosSemanasDisponiblesDTO {

    private Integer minSemana;
    private Integer maxSemana;

    private List<Integer> semanasDisponibles;
}

