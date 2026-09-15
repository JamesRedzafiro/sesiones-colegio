package com.sesiones.web.academic.controller;

import com.sesiones.web.academic.entity.Docente;
import com.sesiones.web.academic.entity.DocenteTema;
import com.sesiones.web.academic.entity.Subarea;
import com.sesiones.web.academic.repository.SubareaRepository;
import com.sesiones.web.academic.services.DocenteService;
import com.sesiones.web.academic.services.DocenteTemaService;
import com.sesiones.web.schedule.entity.HorarioDetalle;
import com.sesiones.web.schedule.repository.HorarioDetalleRepository;
import com.sesiones.web.sessionplan.dto.temarioDTO.SemanaJsonDTO;
import com.sesiones.web.sessionplan.service.TemarioJsonService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("/temarios/docente")
@RequiredArgsConstructor
public class DocenteTemarioController {

    private final DocenteService docenteService;
    private final DocenteTemaService docenteTemaService;
    private final SubareaRepository subareaRepository;
    private final HorarioDetalleRepository horarioDetalleRepository;
    private final TemarioJsonService temarioJsonService;

    @GetMapping
    public String verTemarioDocente(
            @RequestParam(required = false) Long docenteId,
            @RequestParam(required = false) Long subareaId,
            @RequestParam(required = false) String grado,
            Model model) {

        List<Docente> docentes = docenteService.obtenerActivos();
        Docente docenteSeleccionado;
        if (docenteId != null) {
            docenteSeleccionado = docenteService.obtenerPorId(docenteId)
                    .orElse(docenteService.obtenerDocenteActivoDefault());
        } else {
            docenteSeleccionado = docenteService.obtenerDocenteActivoDefault();
        }

        // Obtener cursos/subáreas y grados que dicta este docente según su horario
        List<HorarioDetalle> horarioDocente = horarioDetalleRepository.findByDocenteRefId(docenteSeleccionado.getId());
        Set<CursoOpcion> cursosDocente = new LinkedHashSet<>();
        for (HorarioDetalle hd : horarioDocente) {
            if (hd.getSubarea() != null && hd.getGrado() != null) {
                cursosDocente.add(new CursoOpcion(hd.getSubarea().getId(), hd.getSubarea().getNombre(), hd.getGrado()));
            }
        }

        // Si no tiene cursos asignados aún en su horario, permitir escoger entre subáreas del sistema
        if (cursosDocente.isEmpty()) {
            List<Subarea> allSubareas = subareaRepository.findAll();
            for (Subarea s : allSubareas) {
                cursosDocente.add(new CursoOpcion(s.getId(), s.getNombre(), "I nivel"));
            }
        }

        // Curso seleccionado (por defecto el primero disponible)
        CursoOpcion cursoActual = null;
        if (subareaId != null && grado != null) {
            for (CursoOpcion c : cursosDocente) {
                if (c.getSubareaId().equals(subareaId) && c.getGrado().equalsIgnoreCase(grado)) {
                    cursoActual = c;
                    break;
                }
            }
            if (cursoActual == null) {
                Subarea s = subareaRepository.findById(subareaId).orElse(null);
                if (s != null) {
                    cursoActual = new CursoOpcion(s.getId(), s.getNombre(), grado);
                }
            }
        }

        if (cursoActual == null && !cursosDocente.isEmpty()) {
            cursoActual = cursosDocente.iterator().next();
        }

        // Construir lista de 42 semanas para el curso seleccionado
        List<SemanaFilaDTO> semanasFilas = new ArrayList<>();
        if (cursoActual != null) {
            Map<Integer, DocenteTema> customTemasMap = new HashMap<>();
            List<DocenteTema> customTemas = docenteTemaService.obtenerTemasPorCurso(
                    docenteSeleccionado.getId(), cursoActual.getSubareaId(), cursoActual.getGrado());
            for (DocenteTema dt : customTemas) {
                customTemasMap.put(dt.getNumeroSemana(), dt);
            }

            for (int sem = 1; sem <= 42; sem++) {
                SemanaJsonDTO baseJson = temarioJsonService.obtenerSemana(cursoActual.getSubareaNombre(), cursoActual.getGrado(), sem);
                DocenteTema custom = customTemasMap.get(sem);

                SemanaFilaDTO fila = new SemanaFilaDTO();
                fila.setNumeroSemana(sem);
                fila.setSemanaLabel("S" + sem);

                if (baseJson != null) {
                    fila.setBim(baseJson.getBim() != null ? baseJson.getBim() : "");
                    fila.setUnidad(baseJson.getUnidad() != null ? baseJson.getUnidad() : "");
                    fila.setFechas((baseJson.getFechaInicio() != null ? baseJson.getFechaInicio() : "") + " al " +
                                   (baseJson.getFechaFin() != null ? baseJson.getFechaFin() : ""));
                    fila.setTemaBase(baseJson.getTema() != null ? baseJson.getTema() : "");
                } else {
                    fila.setBim("");
                    fila.setUnidad("");
                    fila.setFechas("");
                    fila.setTemaBase("");
                }

                if (custom != null && custom.getTema() != null && !custom.getTema().isBlank()) {
                    fila.setTemaActual(custom.getTema());
                    fila.setAcotacion(custom.getAcotacion());
                    fila.setEsPersonalizado(true);
                } else {
                    fila.setTemaActual(fila.getTemaBase());
                    fila.setAcotacion(baseJson != null ? baseJson.getAcotacion() : null);
                    fila.setEsPersonalizado(false);
                }

                semanasFilas.add(fila);
            }
        }

        model.addAttribute("docentes", docentes);
        model.addAttribute("docenteSeleccionado", docenteSeleccionado);
        model.addAttribute("cursosDocente", cursosDocente);
        model.addAttribute("cursoActual", cursoActual);
        model.addAttribute("semanasFilas", semanasFilas);

        return "temarios/docente-temario";
    }

    @PostMapping("/guardar-semana")
    public String guardarTemaSemana(
            @RequestParam Long docenteId,
            @RequestParam Long subareaId,
            @RequestParam String grado,
            @RequestParam Integer numeroSemana,
            @RequestParam String tema,
            @RequestParam(required = false) String acotacion) {

        docenteTemaService.guardarTema(docenteId, subareaId, grado, numeroSemana, tema, acotacion);
        String gradoEncoded = java.net.URLEncoder.encode(grado, java.nio.charset.StandardCharsets.UTF_8);
        return "redirect:/temarios/docente?docenteId=" + docenteId + "&subareaId=" + subareaId + "&grado=" + gradoEncoded + "&guardadoSemana=" + numeroSemana;
    }

    @Data
    public static class CursoOpcion {
        private final Long subareaId;
        private final String subareaNombre;
        private final String grado;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            CursoOpcion that = (CursoOpcion) o;
            return Objects.equals(subareaId, that.subareaId) && Objects.equals(grado, that.grado);
        }

        @Override
        public int hashCode() {
            return Objects.hash(subareaId, grado);
        }
    }

    @Data
    public static class SemanaFilaDTO {
        private Integer numeroSemana;
        private String semanaLabel;
        private String bim;
        private String unidad;
        private String fechas;
        private String temaBase;
        private String temaActual;
        private String acotacion;
        private boolean esPersonalizado;
    }
}
