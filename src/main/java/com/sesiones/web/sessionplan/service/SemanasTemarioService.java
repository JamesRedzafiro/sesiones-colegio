package com.sesiones.web.sessionplan.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.sesiones.web.sessionplan.dto.semanaDTO.TemariosSemanasDisponiblesDTO;

@Service
public class SemanasTemarioService {

    public TemariosSemanasDisponiblesDTO obtenerSemanasDisponibles() {
        List<Integer> semanas = new ArrayList<>();
        for (int i = 1; i <= 42; i++) {
            semanas.add(i);
        }

        TemariosSemanasDisponiblesDTO dto = new TemariosSemanasDisponiblesDTO();
        dto.setMinSemana(1);
        dto.setMaxSemana(42);
        dto.setSemanasDisponibles(semanas);
        return dto;
    }

    public boolean semanaExisteEnTemario(Integer numeroSemana) {
        return numeroSemana != null && numeroSemana >= 1 && numeroSemana <= 42;
    }
}
