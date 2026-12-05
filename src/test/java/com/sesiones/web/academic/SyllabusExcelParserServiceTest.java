package com.sesiones.web.academic;

import com.sesiones.web.academic.entity.Area;
import com.sesiones.web.academic.entity.Docente;
import com.sesiones.web.academic.entity.DocenteTema;
import com.sesiones.web.academic.entity.Subarea;
import com.sesiones.web.academic.repository.AreaRepository;
import com.sesiones.web.academic.repository.DocenteRepository;
import com.sesiones.web.academic.repository.DocenteTemaRepository;
import com.sesiones.web.academic.repository.SubareaRepository;
import com.sesiones.web.academic.services.SyllabusExcelParserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class SyllabusExcelParserServiceTest {

    private DocenteRepository docenteRepository;
    private AreaRepository areaRepository;
    private SubareaRepository subareaRepository;
    private DocenteTemaRepository docenteTemaRepository;
    private SyllabusExcelParserService service;

    private List<DocenteTema> savedTemas;

    @BeforeEach
    void setUp() {
        docenteRepository = Mockito.mock(DocenteRepository.class);
        areaRepository = Mockito.mock(AreaRepository.class);
        subareaRepository = Mockito.mock(SubareaRepository.class);
        docenteTemaRepository = Mockito.mock(DocenteTemaRepository.class);
        savedTemas = new ArrayList<>();

        Docente mockDocente = new Docente();
        mockDocente.setId(10L);
        mockDocente.setNombre("Prof. LIZETH CASTRO");

        when(docenteRepository.findByNombreIgnoreCase(anyString())).thenReturn(Optional.of(mockDocente));
        when(docenteRepository.findById(10L)).thenReturn(Optional.of(mockDocente));
        when(docenteRepository.save(any(Docente.class))).thenAnswer(i -> {
            Docente d = i.getArgument(0);
            d.setId(10L);
            return d;
        });

        when(areaRepository.findByNombreIgnoreCase(anyString())).thenAnswer(i -> {
            String name = i.getArgument(0);
            Area a = new Area();
            a.setId(1L);
            a.setNombre(name);
            return Optional.of(a);
        });

        when(subareaRepository.findByNombreIgnoreCase(anyString())).thenAnswer(i -> {
            String name = i.getArgument(0);
            Subarea s = new Subarea();
            s.setId(2L);
            s.setNombre(name);
            return Optional.of(s);
        });

        when(docenteTemaRepository.findByDocenteIdAndSubareaIdAndGradoAndNumeroSemana(any(), any(), any(), any()))
                .thenReturn(Optional.empty());

        when(docenteTemaRepository.save(any(DocenteTema.class))).thenAnswer(i -> {
            DocenteTema dt = i.getArgument(0);
            savedTemas.add(dt);
            return dt;
        });

        service = new SyllabusExcelParserService(docenteRepository, areaRepository, subareaRepository, docenteTemaRepository);
    }

    @Test
    void testImportarDesdeStreamSyllabus2026() throws Exception {
        try (InputStream is = getClass().getResourceAsStream("/static/SYLLABUS 2026.xlsx")) {
            assertNotNull(is, "El archivo SYLLABUS 2026.xlsx debe existir en /static/");

            SyllabusExcelParserService.ResultadoImportacion res = service.importarDesdeStream(is, null);

            assertNotNull(res);
            assertEquals("Prof. LIZETH CASTRO", res.getDocenteNombre(), "Debe detectar al docente LIZETH CASTRO del encabezado");
            assertEquals(11, res.getTotalCursos(), "Debe procesar las 11 materias/cursos");
            assertTrue(res.getTotalTemas() >= 400, "Debe haber importado al menos 400 temas en total, se obtuvieron: " + res.getTotalTemas());
            assertEquals(res.getTotalTemas(), savedTemas.size(), "Todos los temas deben haberse guardado");

            // Validar que se hayan importado temas de Comunicación, Matemática, etc.
            assertTrue(res.getCursos().stream().anyMatch(c -> c.contains("Comunicación")));
            assertTrue(res.getCursos().stream().anyMatch(c -> c.contains("Matemática")));
            assertTrue(res.getCursos().stream().anyMatch(c -> c.contains("Razonamiento Verbal")));
            assertTrue(res.getCursos().stream().anyMatch(c -> c.contains("Arte y Cultura")));
            assertTrue(res.getCursos().stream().anyMatch(c -> c.contains("Religión")));
            assertTrue(res.getCursos().stream().anyMatch(c -> c.contains("Educación Física")));
        }
    }
}
