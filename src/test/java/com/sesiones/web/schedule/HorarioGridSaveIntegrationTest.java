package com.sesiones.web.schedule;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sesiones.web.WebApplication;
import com.sesiones.web.academic.entity.Area;
import com.sesiones.web.academic.entity.Subarea;
import com.sesiones.web.academic.entity.Tema;
import com.sesiones.web.academic.repository.AreaRepository;
import com.sesiones.web.academic.repository.SubareaRepository;
import com.sesiones.web.academic.repository.TemaRepository;
import com.sesiones.web.schedule.dto.HorarioSeleccionDTO;
import com.sesiones.web.schedule.dto.PeriodoGridRequestDTO;
import com.sesiones.web.schedule.entity.HorarioDetalle;
import com.sesiones.web.schedule.entity.HorarioPeriodo;
import com.sesiones.web.schedule.repository.HorarioDetalleRepository;
import com.sesiones.web.schedule.repository.HorarioPeriodoRepository;

import jakarta.transaction.Transactional;

@SpringBootTest(classes = WebApplication.class)
@AutoConfigureMockMvc
@Transactional
class HorarioGridSaveIntegrationTest {


    @Autowired
    private MockMvc mockMvc;


    private ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private HorarioPeriodoRepository horarioPeriodoRepository;

    @Autowired
    private HorarioDetalleRepository horarioDetalleRepository;

    @Autowired
    private AreaRepository areaRepository;

    @Autowired
    private SubareaRepository subareaRepository;

    @Autowired
    private TemaRepository temaRepository;


    @BeforeEach
    void setup() {
        // Limpiar en orden inverso a las llaves foráneas para evitar errores
        horarioDetalleRepository.deleteAll();
        horarioPeriodoRepository.deleteAll();
        temaRepository.deleteAll();
        subareaRepository.deleteAll();
        areaRepository.deleteAll();
    }
    
    @Test
    void guardarGrid_deberia_crear_horario_detalles() throws Exception {
        // Arrange: período
        
        HorarioPeriodo periodo = new HorarioPeriodo();
        periodo.setAnio(2026);
        periodo.setPeriodo("I");
        periodo.setFechaInicio(LocalDate.of(2026, 1, 1));
        periodo.setFechaFin(LocalDate.of(2026, 12, 31));
        periodo = horarioPeriodoRepository.save(periodo);

        // Arrange: área/subárea con al menos un tema
        Area area = new Area();
        area.setNombre("Matematica");
        area = areaRepository.save(area);

        Subarea subarea = new Subarea();
        subarea.setNombre("Trigonometria");
        subarea.setArea(area);
        subarea = subareaRepository.save(subarea);

        Tema tema = new Tema();
        tema.setNumeroSemana(13);
        tema.setDescripcion("Ecuaciones");
        tema.setGrado("6° Secundaria");
        tema.setExtra(null);
        tema.setSubarea(subarea);
        tema = temaRepository.save(tema);

        // Request: asignar 2 celdas (Lunes_1 y Lunes_2)
        HorarioSeleccionDTO sel1 = new HorarioSeleccionDTO();
        sel1.setSubareaId(subarea.getId());
        sel1.setGrado("6° Secundaria");

        HorarioSeleccionDTO sel2 = new HorarioSeleccionDTO();
        sel2.setSubareaId(subarea.getId());
        sel2.setGrado("6° Secundaria");

        PeriodoGridRequestDTO request = new PeriodoGridRequestDTO();
        request.setDocente("TEST_DOCENTE");

        Map<String, HorarioSeleccionDTO> celdas = new HashMap<>();
        celdas.put("Lunes_1", sel1);
        celdas.put("Lunes_2", sel2);
        request.setCeldas(celdas);

        // Request y Act: Enviar como formulario web (APPLICATION_FORM_URLENCODED)
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .post("/horarios/{periodoId}/grid", periodo.getId())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("docente", "TEST_DOCENTE")
                        .param("celdas[Lunes_1].subareaId", String.valueOf(subarea.getId()))
                        .param("celdas[Lunes_1].grado", "6° Secundaria")
                        .param("celdas[Lunes_2].subareaId", String.valueOf(subarea.getId()))
                        .param("celdas[Lunes_2].grado", "6° Secundaria"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().is3xxRedirection());

        // Assert
        java.util.List<HorarioDetalle> detalles = horarioDetalleRepository.findByHorarioPeriodoId(periodo.getId());
        assertThat(detalles).hasSize(2);
        assertThat(detalles.get(0).getDocente()).isEqualTo("TEST_DOCENTE");
    }
}

