package com.sesiones.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import com.sesiones.web.sessionplan.dto.semanaDTO.SemanaDTO;

class SemanaDTOTest {

    @Test
    void testSemanaDTOCreation() {
        // 1. Creamos una instancia limpia del DTO
        SemanaDTO semana = new SemanaDTO();
        semana.setNumeroSemana(13);
        semana.setFechaInicio("26/05/2026");

        // 2. Verificamos que los datos se guardan y leen correctamente
        assertEquals(13, semana.getNumeroSemana());
        assertEquals("26/05/2026", semana.getFechaInicio());
    }
}