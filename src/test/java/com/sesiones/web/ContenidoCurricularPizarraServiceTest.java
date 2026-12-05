package com.sesiones.web;

import com.sesiones.web.sessionplan.dto.momentosDTO.MomentosDTO;
import com.sesiones.web.sessionplan.service.ContenidoCurricularPizarraService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ContenidoCurricularPizarraServiceTest {

    private ContenidoCurricularPizarraService service;

    @BeforeEach
    void setUp() {
        service = new ContenidoCurricularPizarraService();
    }

    private void assertCalidadPizarra(MomentosDTO dto, String tema) {
        assertNotNull(dto, "El DTO no debe ser nulo");
        assertNotNull(dto.getInicioDesc(), "El inicio no debe ser nulo para " + tema);
        assertNotNull(dto.getDesarrolloDesc(), "El desarrollo no debe ser nulo para " + tema);
        assertNotNull(dto.getCierreDesc(), "El cierre no debe ser nulo para " + tema);

        String desc = dto.getDesarrolloDesc().toLowerCase();
        // Verificar que NO existan placeholders ni frases de relleno
        assertFalse(desc.contains("saluda cordialmente"), "No debe tener relleno de saludo");
        assertFalse(desc.contains("saberes previos"), "No debe tener frases de relleno de saberes previos");
        assertFalse(desc.contains("enunciado con datos numéricos"), "No debe tener plantillas sin rellenar");
        assertFalse(desc.contains("solución final justificada"), "No debe tener texto meta-descriptivo");

        // Debe tener mínimo 2 problemas/ejemplos resueltos o esquemas
        assertTrue(desc.contains("problema") || desc.contains("ejemplo") || desc.contains("pregunta"),
                "Debe contener problemas resueltos paso a paso");
    }

    @Test
    @DisplayName("Semana 30 - Química: Balance de Ecuaciones Químicas")
    void testSemana30QuimicaBalance() {
        MomentosDTO dto = service.generarClasePizarra("Ciencias", "Química", "II Secundaria", "Secundaria",
                "Balance de Ecuaciones Químicas", "15 min", "60 min", "15 min", 1, 2);

        assertCalidadPizarra(dto, "Balance de Ecuaciones Químicas");
        assertTrue(dto.getDesarrolloDesc().contains("C₃H₈ + 5 O₂ → 3 CO₂ + 4 H₂O"), "Debe tener balance por tanteo resuelto");
        assertTrue(dto.getDesarrolloDesc().contains("3 Cu + 8 HNO₃ → 3 Cu(NO₃)₂ + 2 NO + 4 H₂O"), "Debe tener balance redox resuelto");
        assertTrue(dto.getDesarrolloDesc().contains("Lavoisier"), "Debe mencionar la ley de conservación");
    }

    @Test
    @DisplayName("Semana 30 - Álgebra: Funciones IV")
    void testSemana30AlgebraFuncionesIV() {
        MomentosDTO dto = service.generarClasePizarra("Matemática", "Álgebra", "I Secundaria", "Secundaria",
                "Funciones IV", "15 min", "60 min", "15 min", 1, 1);

        assertCalidadPizarra(dto, "Funciones IV");
        assertTrue(dto.getDesarrolloDesc().contains("Inversa") || dto.getDesarrolloDesc().contains("f⁻¹"), "Debe explicar función inversa");
        assertTrue(dto.getDesarrolloDesc().contains("Composición") || dto.getDesarrolloDesc().contains("f ∘ g"), "Debe explicar composición");
    }

    @Test
    @DisplayName("Semana 30 - Álgebra: Logaritmos II")
    void testSemana30AlgebraLogaritmosII() {
        MomentosDTO dto = service.generarClasePizarra("Matemática", "Álgebra", "II Secundaria", "Secundaria",
                "Logaritmos II", "15 min", "60 min", "15 min", 1, 1);

        assertCalidadPizarra(dto, "Logaritmos II");
        assertTrue(dto.getDesarrolloDesc().contains("C.V.A.") || dto.getDesarrolloDesc().contains("Condición de Existencia"), "Debe explicar CVA");
        assertTrue(dto.getDesarrolloDesc().contains("log"), "Debe contener logaritmos");
    }

    @Test
    @DisplayName("Semana 30 - Álgebra: Funciones II (parte 1)")
    void testSemana30AlgebraFuncionesII() {
        MomentosDTO dto = service.generarClasePizarra("Matemática", "Álgebra", "III Secundaria", "Secundaria",
                "Funciones II (parte 1)", "15 min", "60 min", "15 min", 1, 2);

        assertCalidadPizarra(dto, "Funciones II");
        assertTrue(dto.getDesarrolloDesc().contains("Dominio") && dto.getDesarrolloDesc().contains("Rango"), "Debe calcular dominio y rango");
    }

    @Test
    @DisplayName("Semana 30 - Física: FERIADO / Sesión de Consolidación")
    void testSemana30FisicaFeriado() {
        MomentosDTO dto = service.generarClasePizarra("Ciencias", "Física", "I Secundaria", "Secundaria",
                "FERIADO", "15 min", "60 min", "15 min", 1, 1);

        assertCalidadPizarra(dto, "FERIADO");
        assertTrue(dto.getDesarrolloDesc().contains("MRUV"), "Debe incluir formulario de MRUV");
        assertTrue(dto.getDesarrolloDesc().contains("176 metros"), "Debe incluir solución numérica paso a paso");
    }

    @Test
    @DisplayName("Semana 30 - Aritmética: Operaciones combinadas (5to primaria)")
    void testSemana30AritmeticaOperacionesCombinadas() {
        MomentosDTO dto = service.generarClasePizarra("Matemática", "Aritmética", "5to primaria", "Primaria",
                "Operaciones combinadas", "15 min", "60 min", "15 min", 1, 1);

        assertCalidadPizarra(dto, "Operaciones combinadas");
        assertTrue(dto.getDesarrolloDesc().contains("Jerarquía") || dto.getDesarrolloDesc().contains("Nivel"), "Debe explicar jerarquía de operaciones");
        assertTrue(dto.getDesarrolloDesc().contains("38"), "Debe resolver la operación modelo");
    }

    @Test
    @DisplayName("Semana 30 - Aritmética: Múltiplos y divisores (6to primaria)")
    void testSemana30AritmeticaMultiplosDivisores() {
        MomentosDTO dto = service.generarClasePizarra("Matemática", "Aritmética", "6to primaria", "Primaria",
                "Múltiplos y divisores", "15 min", "60 min", "15 min", 1, 1);

        assertCalidadPizarra(dto, "Múltiplos y divisores");
        assertTrue(dto.getDesarrolloDesc().contains("D(36)") || dto.getDesarrolloDesc().contains("CD(36)"), "Debe calcular divisores");
        assertTrue(dto.getDesarrolloDesc().contains("MCM"), "Debe resolver coincidencia de múltiplos");
    }

    @Test
    @DisplayName("Semana 30 - Ciencia y Ambiente: Enfermedades comunes y Prevención en la salud (5to primaria)")
    void testSemana30CienciaEnfermedades() {
        MomentosDTO dto = service.generarClasePizarra("Ciencias", "Ciencia y Ambiente", "5to primaria", "Primaria",
                "Enfermedades comunes y Prevención en la salud", "15 min", "60 min", "15 min", 1, 1);

        assertCalidadPizarra(dto, "Enfermedades comunes y Prevención en la salud");
        assertTrue(dto.getDesarrolloDesc().contains("Bacterias") && dto.getDesarrolloDesc().contains("Virus"), "Debe diferenciar virus y bacterias");
        assertTrue(dto.getDesarrolloDesc().contains("antibióticos"), "Debe explicar el uso de antibióticos");
    }

    @Test
    @DisplayName("Semana 30 - Ciencia y Ambiente: Problemas ambientales y conservación (6to primaria)")
    void testSemana30CienciaProblemasAmbientales() {
        MomentosDTO dto = service.generarClasePizarra("Ciencias", "Ciencia y Ambiente", "6to primaria", "Primaria",
                "Problemas ambientales y conservación", "15 min", "60 min", "15 min", 1, 1);

        assertCalidadPizarra(dto, "Problemas ambientales y conservación");
        assertTrue(dto.getDesarrolloDesc().contains("Calentamiento Global") || dto.getDesarrolloDesc().contains("Efecto Invernadero"), "Debe explicar calentamiento global");
        assertTrue(dto.getDesarrolloDesc().contains("3R"), "Debe explicar las 3R");
    }

    @Test
    @DisplayName("Semana 30 - Trigonometría: Geometría analítica III (6to primaria)")
    void testSemana30TrigonometriaGeometriaAnalitica() {
        MomentosDTO dto = service.generarClasePizarra("Matemática", "Trigonometría", "6to primaria", "Primaria",
                "Geometría analítica III", "15 min", "60 min", "15 min", 1, 1);

        assertCalidadPizarra(dto, "Geometría analítica III");
        assertTrue(dto.getDesarrolloDesc().contains("Ax + By + C = 0"), "Debe incluir ecuación de la recta");
        assertTrue(dto.getDesarrolloDesc().contains("4 unidades"), "Debe resolver distancia punto-recta");
    }

    @Test
    @DisplayName("Motor Universal: Tema matemático personalizado")
    void testMotorUniversalMatematicas() {
        MomentosDTO dto = service.generarClasePizarra("Matemática", "Geometría", "4to secundaria", "Secundaria",
                "Teorema de Poncelet y Pitot", "15 min", "60 min", "15 min", 1, 1);

        assertCalidadPizarra(dto, "Teorema de Poncelet y Pitot");
        assertTrue(dto.getDesarrolloDesc().contains("C.S. = {8}"), "Debe resolver ejercicio numérico paso a paso");
    }
}
