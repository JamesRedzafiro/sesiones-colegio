package com.sesiones.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sesiones.web.ai.service.GeminiService;
import com.sesiones.web.sessionplan.dto.momentosDTO.MomentosDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GeminiServiceTest {

    @Test
    void testGenerarMomentosConRespaldoOApiKey() {
        ObjectMapper objectMapper = new ObjectMapper();
        String apiKey = System.getenv("GEMINI_API_KEY") != null ? System.getenv("GEMINI_API_KEY") : "";
        GeminiService geminiService = new GeminiService(
                apiKey,
                "gemini-3.1-flash-lite",
                objectMapper
        );

        MomentosDTO momentos = geminiService.generarMomentos(
                "Matemáticas",
                "Álgebra",
                "I Secundaria",
                "Secundaria",
                "Teoría de Exponentes I",
                90
        );

        assertNotNull(momentos, "Los momentos no deben ser nulos");
        assertEquals("15 min", momentos.getInicioTiempo());
        assertEquals("60 min", momentos.getDesarrolloTiempo());
        assertEquals("15 min", momentos.getCierreTiempo());

        assertNotNull(momentos.getInicioDesc(), "Inicio debe tener descripción");
        assertNotNull(momentos.getDesarrolloDesc(), "Desarrollo debe tener descripción");
        assertNotNull(momentos.getCierreDesc(), "Cierre debe tener descripción");

        // Verificar que contenga texto pedagógico válido
        assertTrue(momentos.getInicioDesc().length() > 20);
        assertTrue(momentos.getDesarrolloDesc().length() > 20);
        assertTrue(momentos.getCierreDesc().length() > 20);

        System.out.println("=== MOMENTOS GENERADOS CON ÉXITO ===");
        System.out.println("INICIO: " + momentos.getInicioDesc().substring(0, Math.min(100, momentos.getInicioDesc().length())) + "...");
        System.out.println("DESARROLLO: " + momentos.getDesarrolloDesc().substring(0, Math.min(100, momentos.getDesarrolloDesc().length())) + "...");
        System.out.println("CIERRE: " + momentos.getCierreDesc().substring(0, Math.min(100, momentos.getCierreDesc().length())) + "...");
    }
}
