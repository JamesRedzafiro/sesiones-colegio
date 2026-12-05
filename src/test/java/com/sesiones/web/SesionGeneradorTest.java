package com.sesiones.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sesiones.web.academic.repository.PropositoRepository;
import com.sesiones.web.ai.service.GeminiService;
import com.sesiones.web.schedule.repository.HorarioDetalleRepository;
import com.sesiones.web.sessionplan.dto.SesionDTO.SesionDTO;
import com.sesiones.web.sessionplan.dto.momentosDTO.MomentosDTO;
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
import java.util.List;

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
        com.sesiones.web.academic.repository.SubareaRepository subareaRepository = Mockito.mock(com.sesiones.web.academic.repository.SubareaRepository.class);
        geminiService = Mockito.mock(GeminiService.class);
        com.sesiones.web.academic.services.DocenteService docenteService = Mockito.mock(com.sesiones.web.academic.services.DocenteService.class);
        com.sesiones.web.academic.services.DocenteTemaService docenteTemaService = Mockito.mock(com.sesiones.web.academic.services.DocenteTemaService.class);
        com.sesiones.web.sessionplan.service.ContinuidadMemoriaService continuidadMemoriaService = new com.sesiones.web.sessionplan.service.ContinuidadMemoriaService();

        when(horarioDetalleRepository.findByDocente(Mockito.anyString())).thenReturn(Collections.emptyList());
        when(propositoRepository.findAll()).thenReturn(Collections.emptyList());

        when(geminiService.generarMomentos(Mockito.any(), Mockito.any(), Mockito.any(),
                Mockito.any(), Mockito.any(), Mockito.anyInt(), Mockito.anyInt(), Mockito.anyInt(), Mockito.any()))
                .thenAnswer(inv -> {
                    MomentosDTO m = new MomentosDTO();
                    m.setInicioTiempo("15 min");
                    m.setDesarrolloTiempo("60 min");
                    m.setCierreTiempo("15 min");
                    m.setInicioDesc("<p>Inicio</p>");
                    m.setDesarrolloDesc("<p>Desarrollo</p>");
                    m.setCierreDesc("<p>Cierre</p>");
                    m.setResumenContinuidad("Resumen de clase");
                    return m;
                });

        sesionGeneradorService = new SesionGeneradorService(
                horarioDetalleRepository,
                propositoRepository,
                subareaRepository,
                temarioJsonService,
                geminiService,
                docenteService,
                docenteTemaService,
                continuidadMemoriaService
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
        assertEquals("5to primaria", s1.getDatos().getGrado().toLowerCase());
        assertEquals("Primaria", s1.getDatos().getNivel());
        assertEquals("Ciencia y Tecnología", s1.getDatos().getArea());
        assertNotNull(s1.getProposito());
        assertNotNull(s1.getProposito().getCompetencia());

        // Verificar una sesión de secundaria (Lunes: Álgebra - I nivel)
        SesionDTO s4 = semana.getSesiones().get(3);
        assertEquals("Lunes", s4.getDia());
        assertEquals("Álgebra", s4.getDatos().getSubarea());
        assertEquals("i nivel", s4.getDatos().getGrado().toLowerCase());
        assertEquals("Secundaria", s4.getDatos().getNivel());
        assertEquals("Matemática", s4.getDatos().getArea());
        assertTrue(s4.getDatos().getTitulo().contains("Introducción al Álgebra"));
        assertTrue(s4.getDatos().getTitulo().contains("Parte 1"), "Debe indicar Parte 1 de la secuencia pedagógica");
    }

    @Test
    void testContinuidadSemana29() {
        SemanaDTO semana = sesionGeneradorService.generarSemana("Prof. James Piñas", 29, null, null);
        assertNotNull(semana);
        assertEquals(29, semana.getNumeroSemana());
        assertEquals(14, semana.getSesiones().size());

        // En semana 29, Viernes: Física (I, II, III nivel) con tema "Choques y Colisiones II"
        // Sesiones 11, 12, 13 (índices en la lista ordenada por horario)
        List<SesionDTO> fisicaSesiones = semana.getSesiones().stream()
                .filter(s -> "Física".equalsIgnoreCase(s.getDatos().getSubarea()))
                .toList();

        assertEquals(3, fisicaSesiones.size(), "Debe haber 3 clases de Física en la semana");

        SesionDTO fis1 = fisicaSesiones.get(0); // I nivel
        SesionDTO fis2 = fisicaSesiones.get(1); // II nivel
        SesionDTO fis3 = fisicaSesiones.get(2); // III nivel

        assertEquals("I nivel", fis1.getDatos().getGrado());
        assertTrue(fis1.getDatos().getTitulo().contains("Parte 1: Conceptos y Leyes Fundamentales"));

        assertEquals("II nivel", fis2.getDatos().getGrado());
        assertTrue(fis2.getDatos().getTitulo().contains("Parte 2: Modelos y Ejemplos de Aplicación"));

        assertEquals("III nivel", fis3.getDatos().getGrado());
        assertTrue(fis3.getDatos().getTitulo().contains("Parte 3: Ejercicios Complejos y Retos"));

        // En semana 29, Miércoles: Química (II y III nivel) con tema "Reacciones Químicas III" (2 partes)
        List<SesionDTO> quimicaSesiones = semana.getSesiones().stream()
                .filter(s -> "Química".equalsIgnoreCase(s.getDatos().getSubarea()))
                .toList();

        assertEquals(2, quimicaSesiones.size(), "Debe haber 2 clases de Química");
        assertTrue(quimicaSesiones.get(0).getDatos().getTitulo().contains("Parte 1: Conceptos y Fundamentos"));
        assertTrue(quimicaSesiones.get(1).getDatos().getTitulo().contains("Parte 2: Ejercicios y Aplicación Práctica"));
    }
}
