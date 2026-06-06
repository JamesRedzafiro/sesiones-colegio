package com.sesiones.web.sessionplan.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sesiones.web.academic.repository.TemaRepository;
import com.sesiones.web.sessionplan.dto.semanaDTO.TemariosSemanasDisponiblesDTO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SemanasTemarioService {

    private final TemaRepository temaRepository;

    public TemariosSemanasDisponiblesDTO obtenerSemanasDisponibles() {
        Integer min = temaRepository.findMinNumeroSemana();
        Integer max = temaRepository.findMaxNumeroSemana();

        List<Integer> distincts;
        if (min == null || max == null) {
            distincts = List.of();
            min = 0;
            max = 0;
        } else {
            distincts = temaRepository.findDistinctNumeroSemanaBetween(min, max);
        }

        TemariosSemanasDisponiblesDTO dto = new TemariosSemanasDisponiblesDTO();
        dto.setMinSemana(min);
        dto.setMaxSemana(max);
        dto.setSemanasDisponibles(distincts);
        return dto;
    }

    public boolean semanaExisteEnTemario(Integer numeroSemana) {
        if (numeroSemana == null) return false;
        // Existe si está en los números distintos.
        return temaRepository.findDistinctNumeroSemanaBetween(numeroSemana, numeroSemana).stream().findFirst().isPresent();
    }
}

