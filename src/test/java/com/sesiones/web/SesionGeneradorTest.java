package com.sesiones.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sesiones.web.academic.repository.PropositoRepository;
import com.sesiones.web.ai.service.GeminiService;
import com.sesiones.web.schedule.repository.HorarioDetalleRepository;
import com.sesiones.web.sessionplan.dto.SesionDTO.SesionDTO;
import com.sesiones.web.sessionplan.dto.semanaDTO.SemanaDTO;
import com.sesiones.web.sessionplan.dto.temarioDTO.SemanaJsonDTO;
import com.sesiones.web.sessionplan.dto.temarioDTO.TemarioJsonDTO;
import com.sesiones.web.sessionplan.service.SesionGeneradorService;
import com.sesiones.web.sessionplan.service.TemarioJsonService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class SesionGeneradorTest {

    private TemarioJsonService temarioJsonService;
    private SesionGeneradorService sesionGeneradorService;
    private HorarioDetalleRepository horarioDetalleRepository;
    private PropositoRepository propositoRepository;
    private GeminiService geminiService;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper();
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        temarioJsonService = new TemarioJsonService(objectMapper, resolver);
        temarioJsonService.init();

        horarioDetalleRepository = Mockito.mock(HorarioDetalleRepository.class);
        propositoRepository = Mockito.mock(PropositoRepository.class);
        geminiService = Mockito.mock(GeminiService.class);

        when(horarioDetalleRepository.findByDocente(Mockito.anyString())).thenReturn(Collections.emptyList());
        when(propositoRepository.findAll()).thenReturn(Collections.emptyList());

        sesionGeneradorService = new SesionGeneradorService(
                horarioDetalleRepository,
                propositoRepository,
                temarioJsonService,
                geminiService
        );
    }

    @Test
    void testTemarioJsonServiceLoadsData() {
        TemarioJsonDTO algebra1 = temarioJsonService.obtenerTemario("Álgebra", "I Secundaria");
        assertNotNull(algebra1, "Debe encontrar el temario de Álgebra I Secundaria");
        assertEquals("Matemáticas", algebra1.getArea());
        assertFalse(algebra1.getSemanas().isEmpty(), "Debe tener semanas programadas");

        SemanaJsonDTO semana2 = temarioJsonService.obtenerSemana("Álgebra", "I Secundaria", 2);
        assertNotNull(semana2, "Debe existir la semana 2");
        assertEquals("Introducción al Álgebra", semana2.getTema());
    }

    @Test
    void testGenerarSemanaPredeterminada() {
        SemanaDTO semana = sesionGeneradorService.generarSemana("Prof. James Piñas", 2, null, null);

        assertNotNull(semana);
        assertEquals(2, semana.getNumeroSemana());
        assertNotNull(semana.getSesiones());
        assertEquals(14, semana.getSesiones().size(), "El horario semanal debe contener exactamente 14 sesiones");

        // Verificar la primera sesión (Lunes: Ciencia y Ambiente - 5to Primaria)
        SesionDTO s1 = semana.getSesiones().get(0);
        assertEquals("Lunes", s1.getDia());
        assertEquals("Ciencia y Ambiente", s1.getDatos().getSubarea());
        assertEquals("5to Primaria", s1.getDatos().getGrado());
        assertEquals("Primaria", s1.getDatos().getNivel());
        assertEquals("Ciencias", s1.getDatos().getArea());
        assertNotNull(s1.getProposito());
        assertNotNull(s1.getProposito().getCompetencia());

        // Verificar una sesión de secundaria (Lunes: Álgebra - I Secundaria)
        SesionDTO s4 = semana.getSesiones().get(3);
        assertEquals("Lunes", s4.getDia());
        assertEquals("Álgebra", s4.getDatos().getSubarea());
        assertEquals("I Secundaria", s4.getDatos().getGrado());
        assertEquals("Secundaria", s4.getDatos().getNivel());
        assertEquals("Matemáticas", s4.getDatos().getArea());
        assertEquals("Introducción al Álgebra", s4.getDatos().getTitulo());
    }
}
