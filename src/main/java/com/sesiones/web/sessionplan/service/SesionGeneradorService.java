package com.sesiones.web.sessionplan.service;

import com.sesiones.web.academic.dto.PropositoDTO;
import com.sesiones.web.academic.entity.Docente;
import com.sesiones.web.academic.entity.DocenteTema;
import com.sesiones.web.academic.entity.Proposito;
import com.sesiones.web.academic.entity.Subarea;
import com.sesiones.web.academic.repository.PropositoRepository;
import com.sesiones.web.academic.repository.SubareaRepository;
import com.sesiones.web.academic.services.DocenteService;
import com.sesiones.web.academic.services.DocenteTemaService;
import com.sesiones.web.ai.service.GeminiService;
import com.sesiones.web.schedule.entity.HorarioDetalle;
import com.sesiones.web.schedule.repository.HorarioDetalleRepository;
import com.sesiones.web.sessionplan.dto.SesionDTO.SesionDTO;
import com.sesiones.web.sessionplan.dto.momentosDTO.MomentosDTO;
import com.sesiones.web.sessionplan.dto.semanaDTO.SemanaDTO;
import com.sesiones.web.sessionplan.dto.temarioDTO.SemanaJsonDTO;
import com.sesiones.web.sessionplan.dto.unidadDTO.DatosDTO;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class SesionGeneradorService {

    private static final Logger logger = LoggerFactory.getLogger(SesionGeneradorService.class);

    private final HorarioDetalleRepository horarioDetalleRepository;
    private final PropositoRepository propositoRepository;
    private final SubareaRepository subareaRepository;
    private final TemarioJsonService temarioJsonService;
    private final GeminiService geminiService;
    private final DocenteService docenteService;
    private final DocenteTemaService docenteTemaService;
    private final ContinuidadMemoriaService continuidadMemoriaService;

    // Horario semanal oficial del docente por defecto (14 sesiones de 90 min)
    private static final List<SlotHorario> HORARIO_PREDETERMINADO = List.of(
            // Lunes
            new SlotHorario("Lunes", "Ciencia y Ambiente", "5to primaria", 0, 1),
            new SlotHorario("Lunes", "Álgebra", "III nivel", 0, 3),
            new SlotHorario("Lunes", "Álgebra", "II nivel", 0, 5),
            new SlotHorario("Lunes", "Álgebra", "I nivel", 0, 7),

            // Martes
            new SlotHorario("Martes", "Ciencia y Ambiente", "6to primaria", 1, 1),
            new SlotHorario("Martes", "Trigonometría", "6to primaria", 1, 3),

            // Miércoles
            new SlotHorario("Miércoles", "Química", "II nivel", 2, 1),
            new SlotHorario("Miércoles", "Química", "III nivel", 2, 3),
            new SlotHorario("Miércoles", "Aritmética", "6to primaria", 2, 5),
            new SlotHorario("Miércoles", "Trigonometría", "6to primaria", 2, 7),

            // Viernes
            new SlotHorario("Viernes", "Aritmética", "5to primaria", 4, 1),
            new SlotHorario("Viernes", "Física", "I nivel", 4, 3),
            new SlotHorario("Viernes", "Física", "II nivel", 4, 5),
            new SlotHorario("Viernes", "Física", "III nivel", 4, 7)
    );

    public SemanaDTO generarSemana(String docenteNombre, Integer numeroSemana, String fechaInicioParam, String fechaFinParam) {
        Docente docenteObj = null;
        if (docenteService != null) {
            try {
                if (docenteNombre != null && !docenteNombre.isBlank()) {
                    List<Docente> docentes = docenteService.obtenerTodos();
                    if (docentes != null) {
                        docenteObj = docentes.stream()
                                .filter(d -> d.getNombre().equalsIgnoreCase(docenteNombre.trim()))
                                .findFirst()
                                .orElse(null);
                    }
                }
                if (docenteObj == null) {
                    docenteObj = docenteService.obtenerDocenteActivoDefault();
                }
            } catch (Exception e) {
                logger.warn("Error al buscar docente por nombre: {}", e.getMessage());
            }
        }

        Long finalId = (docenteObj != null) ? docenteObj.getId() : 1L;
        String finalNombre = (docenteObj != null) ? docenteObj.getNombre() : 
                ((docenteNombre != null && !docenteNombre.isBlank()) ? docenteNombre : "Prof. James Piñas");

        return generarSemana(finalId, finalNombre, numeroSemana, fechaInicioParam, fechaFinParam);
    }

    public SemanaDTO generarSemana(Long docenteId, String docenteNombre, Integer numeroSemana, String fechaInicioParam, String fechaFinParam) {
        SemanaDTO semana = new SemanaDTO();
        int numSem = (numeroSemana != null && numeroSemana > 0) ? numeroSemana : 1;
        semana.setNumeroSemana(numSem);

        Long finalDocenteId = (docenteId != null) ? docenteId : 1L;
        String docenteFinal = (docenteNombre != null && !docenteNombre.isBlank()) ? docenteNombre : "Prof. James Piñas";

        if (docenteService != null) {
            try {
                Docente d = (docenteId != null) ? docenteService.obtenerPorId(docenteId).orElse(null) : null;
                if (d == null) {
                    d = docenteService.obtenerDocenteActivoDefault();
                }
                if (d != null) {
                    finalDocenteId = d.getId();
                    if (d.getNombre() != null && !d.getNombre().isBlank()) {
                        docenteFinal = d.getNombre();
                    }
                }
            } catch (Exception e) {
                logger.warn("Error al obtener docente activo: {}", e.getMessage());
            }
        }

        // 1. Buscar horario del docente en BD por su ID
        List<HorarioDetalle> horarioDocente = null;
        try {
            horarioDocente = horarioDetalleRepository.findByDocenteRefId(finalDocenteId);
            if (horarioDocente == null || horarioDocente.isEmpty()) {
                horarioDocente = horarioDetalleRepository.findByDocente(docenteFinal);
            }
            if ((horarioDocente == null || horarioDocente.isEmpty()) && (docenteFinal.contains("James Piñas") || finalDocenteId == 1L)) {
                horarioDocente = horarioDetalleRepository.findAll();
            }
        } catch (Exception e) {
            logger.warn("Error al consultar horarioDetalleRepository: {}", e.getMessage());
        }

        List<SesionDTO> sesionesDeLaSemana = new ArrayList<>();

        if (horarioDocente != null && !horarioDocente.isEmpty()) {
            List<HorarioDetalle> listaOrdenada = new ArrayList<>(horarioDocente);
            listaOrdenada.sort(Comparator.comparingInt((HorarioDetalle d) -> calcularOffsetDia(d.getDia()))
                    .thenComparingInt(HorarioDetalle::getPeriodo));

            logger.info("Planificando sesiones con progresión curricular desde BD para docente '{}' (ID: {}), total clases: {}", 
                    docenteFinal, finalDocenteId, listaOrdenada.size());

            List<SlotPlan> planes = new ArrayList<>();
            for (int i = 0; i < listaOrdenada.size(); i++) {
                HorarioDetalle detalle = listaOrdenada.get(i);
                String subarea = detalle.getSubarea() != null ? detalle.getSubarea().getNombre() : "Curso";
                Long subareaId = detalle.getSubarea() != null ? detalle.getSubarea().getId() : null;
                String grado = normalizarGrado(detalle.getGrado());
                String dia = detalle.getDia();
                int horas = detalle.getHorasPedagogicas() > 0 ? detalle.getHorasPedagogicas() : 2;
                int minutos = horas * 45;
                int offset = calcularOffsetDia(dia);
                int periodo = detalle.getPeriodo() != null ? detalle.getPeriodo() : 1;
                String nivel = determinarNivel(grado);
                String temaBase = obtenerTemaBase(finalDocenteId, subareaId, subarea, grado, numSem);

                planes.add(new SlotPlan(i, dia, offset, periodo, subareaId, subarea, grado, nivel, minutos, temaBase));
            }

            sesionesDeLaSemana = procesarYGenerarSesiones(finalDocenteId, docenteFinal, numSem, planes, fechaInicioParam, fechaFinParam);

        } else if (finalDocenteId == 1L || docenteFinal.contains("James Piñas")) {
            logger.info("Planificando sesiones con progresión curricular para horario predeterminado (14 clases)");

            List<SlotPlan> planes = new ArrayList<>();
            for (int i = 0; i < HORARIO_PREDETERMINADO.size(); i++) {
                SlotHorario slot = HORARIO_PREDETERMINADO.get(i);
                Long subId = subareaRepository.findByNombreIgnoreCase(slot.subarea).map(Subarea::getId).orElse(null);
                String grado = normalizarGrado(slot.grado);
                String nivel = determinarNivel(grado);
                String temaBase = obtenerTemaBase(finalDocenteId, subId, slot.subarea, grado, numSem);

                planes.add(new SlotPlan(i, slot.dia, slot.offsetDias, slot.periodo, subId, slot.subarea, grado, nivel, 90, temaBase));
            }

            sesionesDeLaSemana = procesarYGenerarSesiones(finalDocenteId, docenteFinal, numSem, planes, fechaInicioParam, fechaFinParam);
        }

        semana.setSesiones(sesionesDeLaSemana);
        if (!sesionesDeLaSemana.isEmpty()) {
            semana.setFechaInicio(sesionesDeLaSemana.get(0).getDatos().getFecha());
            semana.setFechaFin(fechaFinParam);
        }

        return semana;
    }

    private List<SesionDTO> procesarYGenerarSesiones(Long docenteId, String docenteFinal, int numSem, List<SlotPlan> planes,
                                                    String fechaInicioParam, String fechaFinParam) {
        // 1. Agrupar slots por continuidad: misma subárea y mismo tema normalizado
        Map<String, List<SlotPlan>> gruposContinuidad = new LinkedHashMap<>();
        for (SlotPlan p : planes) {
            String clave = continuidadMemoriaService.normalizarTexto(p.subarea) + "_" +
                           continuidadMemoriaService.normalizarTexto(p.temaBase);
            gruposContinuidad.computeIfAbsent(clave, k -> new ArrayList<>()).add(p);
        }

        // 2. Asignar progresión pedagógica y títulos a cada grupo
        for (List<SlotPlan> grupo : gruposContinuidad.values()) {
            int total = grupo.size();
            if (total > 1) {
                // Ordenar pedagógicamente: nivel/grado jerárquico, luego día, luego periodo
                grupo.sort(Comparator.comparingInt((SlotPlan s) -> pesoGrado(s.grado))
                        .thenComparingInt(s -> s.offsetDia)
                        .thenComparingInt(s -> s.periodo));
                for (int i = 0; i < total; i++) {
                    SlotPlan s = grupo.get(i);
                    s.parteActual = i + 1;
                    s.totalPartes = total;
                    s.tituloCompleto = generarTituloParte(s.temaBase, s.parteActual, s.totalPartes);
                }
            } else {
                SlotPlan s = grupo.get(0);
                s.parteActual = 1;
                s.totalPartes = 1;
                s.tituloCompleto = s.temaBase;
            }
        }

        // 3. Ejecutar los grupos concurrentemente; dentro de cada grupo se procesa secuencialmente para almacenar en memoria
        List<CompletableFuture<List<SesionConOrden>>> groupFutures = new ArrayList<>();
        for (List<SlotPlan> grupo : gruposContinuidad.values()) {
            groupFutures.add(CompletableFuture.supplyAsync(() -> {
                List<SesionConOrden> resultados = new ArrayList<>();
                for (SlotPlan slot : grupo) {
                    SesionDTO sesion = construirSesion(docenteId, docenteFinal, numSem, slot, fechaInicioParam, fechaFinParam);
                    resultados.add(new SesionConOrden(slot.ordenOriginal, sesion));
                }
                return resultados;
            }));
        }

        CompletableFuture.allOf(groupFutures.toArray(new CompletableFuture[0])).join();

        List<SesionConOrden> todas = new ArrayList<>();
        for (CompletableFuture<List<SesionConOrden>> gf : groupFutures) {
            try {
                todas.addAll(gf.join());
            } catch (Exception e) {
                logger.error("Error al obtener sesiones generadas en paralelo: {}", e.getMessage());
            }
        }

        // 4. Restaurar el orden original del horario escolar
        todas.sort(Comparator.comparingInt(SesionConOrden::getOrden));

        List<SesionDTO> sesionesFinales = new ArrayList<>();
        for (SesionConOrden sco : todas) {
            sesionesFinales.add(sco.getSesion());
        }
        return sesionesFinales;
    }

    private SesionDTO construirSesion(Long docenteId, String docente, Integer numeroSemana, SlotPlan slot,
                                      String fechaInicioParam, String fechaFinParam) {

        SesionDTO sesion = new SesionDTO();
        sesion.setDia(slot.dia);

        String bimUnid = "I BIM / 1RA UNID";
        String nivel = slot.nivel;
        String area = determinarArea(slot.subarea);
        String fechaSesion = "Por definir";

        SemanaJsonDTO semanaJson = temarioJsonService.obtenerSemana(slot.subarea, slot.grado, numeroSemana);
        if (semanaJson != null) {
            String b = semanaJson.getBim() != null ? abreviarBimestre(semanaJson.getBim()) : "I BIM";
            String u = semanaJson.getUnidad() != null ? abreviarUnidad(semanaJson.getUnidad()) : "1RA UNID";
            bimUnid = b + " / " + u;

            String baseFecha = semanaJson.getFechaInicio();
            if (fechaInicioParam != null && !fechaInicioParam.isBlank() && !fechaInicioParam.contains("26/05/2026")) {
                baseFecha = fechaInicioParam;
            }
            fechaSesion = calcularFechaDia(baseFecha, slot.offsetDia);
        } else {
            fechaSesion = calcularFechaDia(fechaInicioParam, slot.offsetDia);
        }

        sesion.setFecha(fechaSesion);

        // 2. Datos Informativos (Sección I)
        DatosDTO datos = new DatosDTO();
        datos.setArea(area);
        datos.setSubarea(slot.subarea);
        datos.setGrado(normalizarGrado(slot.grado));
        datos.setNivel(nivel);
        datos.setBimUnid(bimUnid);
        datos.setSemana(String.valueOf(numeroSemana));
        datos.setTiempo(slot.minutos + " min");
        datos.setTitulo(slot.tituloCompleto);
        datos.setDocente(docente);
        datos.setFecha(fechaSesion);
        sesion.setDatos(datos);

        // 3. Propósito de Aprendizaje (Sección II)
        PropositoDTO propositoDTO = obtenerProposito(docenteId, slot.subareaId, slot.subarea, slot.grado);
        sesion.setProposito(propositoDTO);

        // 4. Momentos de la Sesión con IA y Memoria de Continuidad (Sección III)
        String contextoPrevio = "";
        if (slot.totalPartes > 1 && slot.parteActual > 1) {
            contextoPrevio = continuidadMemoriaService.obtenerContextoPrevio(docenteId, numeroSemana, slot.subarea, slot.temaBase, slot.parteActual);
        }

        MomentosDTO momentos = geminiService.generarMomentos(area, slot.subarea, slot.grado, nivel, slot.temaBase, slot.minutos,
                slot.parteActual, slot.totalPartes, contextoPrevio);

        if (slot.totalPartes > 1) {
            String resumen = (momentos != null) ? momentos.getResumenContinuidad() : "Contenido disciplinar avanzado.";
            continuidadMemoriaService.registrarParte(docenteId, numeroSemana, slot.subarea, slot.temaBase,
                    slot.parteActual, slot.totalPartes, slot.grado, nivel, momentos, resumen);
        }

        sesion.setMomentos(momentos);

        return sesion;
    }

    private String obtenerTemaBase(Long docenteId, Long subareaId, String subarea, String grado, int numeroSemana) {
        String temaClase = "Tema no asignado en el temario";
        SemanaJsonDTO semanaJson = temarioJsonService.obtenerSemana(subarea, grado, numeroSemana);
        if (semanaJson != null && semanaJson.getTema() != null && !semanaJson.getTema().isBlank() && !semanaJson.getTema().equalsIgnoreCase("null")) {
            temaClase = semanaJson.getTema();
        }
        if (docenteId != null && subareaId != null) {
            Optional<DocenteTema> custom = docenteTemaService.obtenerTemaPersonalizado(docenteId, subareaId, grado, numeroSemana);
            if (custom.isPresent() && custom.get().getTema() != null && !custom.get().getTema().isBlank()) {
                temaClase = custom.get().getTema();
            }
        }
        if (temaClase == null || temaClase.isBlank() || "null".equalsIgnoreCase(temaClase) || "None".equalsIgnoreCase(temaClase)) {
            temaClase = subarea + " - Sesión de Aprendizaje";
        }
        return temaClase;
    }

    private int pesoGrado(String grado) {
        if (grado == null) return 50;
        String g = grado.toLowerCase();
        if (g.contains("5to prim") || g.contains("5to p") || g.contains("quinto prim")) return 1;
        if (g.contains("6to prim") || g.contains("6to p") || g.contains("sexto prim")) return 2;
        if (g.contains("v nivel") || g.contains("5to sec") || g.contains("quinto sec")) return 7;
        if (g.contains("iv nivel") || g.contains("4to sec") || g.contains("cuarto sec") || g.contains("4to")) return 6;
        if (g.contains("iii nivel") || g.contains("3ro") || g.contains("3er") || g.contains("tercero") || g.contains("iii")) return 5;
        if (g.contains("ii nivel") || g.contains("2do") || g.contains("segundo") || g.contains("ii")) return 4;
        if (g.contains("i nivel") || g.contains("1ro") || g.contains("1er") || g.contains("primero") || g.contains("i")) return 3;
        if (g.contains("5") || g.contains("quinto")) return 1;
        if (g.contains("6") || g.contains("sexto")) return 2;
        return 50;
    }

    private String generarTituloParte(String temaBase, int parte, int totalPartes) {
        if (totalPartes == 3) {
            return switch (parte) {
                case 1 -> temaBase + " (Parte 1: Conceptos y Leyes Fundamentales)";
                case 2 -> temaBase + " (Parte 2: Modelos y Ejemplos de Aplicación)";
                case 3 -> temaBase + " (Parte 3: Ejercicios Complejos y Retos)";
                default -> temaBase + " (Parte " + parte + " de 3)";
            };
        } else if (totalPartes == 2) {
            return switch (parte) {
                case 1 -> temaBase + " (Parte 1: Conceptos y Fundamentos)";
                case 2 -> temaBase + " (Parte 2: Ejercicios y Aplicación Práctica)";
                default -> temaBase + " (Parte " + parte + " de 2)";
            };
        } else if (totalPartes > 3) {
            return temaBase + " (Parte " + parte + " de " + totalPartes + ")";
        }
        return temaBase;
    }

    public static class SlotPlan {
        int ordenOriginal;
        String dia;
        int offsetDia;
        int periodo;
        Long subareaId;
        String subarea;
        String grado;
        String nivel;
        int minutos;
        String temaBase;
        int parteActual = 1;
        int totalPartes = 1;
        String tituloCompleto;

        public SlotPlan(int ordenOriginal, String dia, int offsetDia, int periodo, Long subareaId, String subarea, String grado, String nivel, int minutos, String temaBase) {
            this.ordenOriginal = ordenOriginal;
            this.dia = dia;
            this.offsetDia = offsetDia;
            this.periodo = periodo;
            this.subareaId = subareaId;
            this.subarea = subarea;
            this.grado = grado;
            this.nivel = nivel;
            this.minutos = minutos;
            this.temaBase = temaBase;
            this.tituloCompleto = temaBase;
        }
    }

    private static class SesionConOrden {
        final int orden;
        final SesionDTO sesion;

        SesionConOrden(int orden, SesionDTO sesion) {
            this.orden = orden;
            this.sesion = sesion;
        }

        int getOrden() { return orden; }
        SesionDTO getSesion() { return sesion; }
    }

    public PropositoDTO obtenerProposito(Long docenteId, Long subareaId, String subarea, String grado) {
        // 1. Intenta buscar en BD para el docente específico
        if (docenteId != null && subareaId != null) {
            try {
                Optional<Proposito> pDoc = propositoRepository.findByDocenteIdAndSubareaId(docenteId, subareaId);
                if (pDoc.isPresent()) {
                    Proposito p = pDoc.get();
                    if (p.getCompetencia() != null && !p.getCompetencia().isBlank()) {
                        PropositoDTO dto = new PropositoDTO();
                        dto.setCompetencia(p.getCompetencia());
                        dto.setDesempeno(p.getDesempeno());
                        dto.setEnfoque(p.getEnfoque());
                        return dto;
                    }
                }
            } catch (Exception e) {
                logger.warn("No se pudo consultar proposito por docente: {}", e.getMessage());
            }
        }

        // 2. Fallback: buscar propósito base global por subárea
        return obtenerProposito(subarea, grado);
    }

    public PropositoDTO obtenerProposito(String subarea, String grado) {
        // Intenta buscar en BD primero
        try {
            List<Proposito> propositos = propositoRepository.findAll();
            for (Proposito p : propositos) {
                if (p.getSubarea() != null && subarea.equalsIgnoreCase(p.getSubarea().getNombre())) {
                    PropositoDTO dto = new PropositoDTO();
                    dto.setCompetencia(p.getCompetencia());
                    dto.setDesempeno(p.getDesempeno());
                    dto.setEnfoque(p.getEnfoque());
                    return dto;
                }
            }
        } catch (Exception e) {
            logger.warn("No se pudo consultar propositoRepository: {}", e.getMessage());
        }

        // Estándares oficiales del Currículo Nacional (CNEB) por subárea
        PropositoDTO dto = new PropositoDTO();
        String sub = subarea.toLowerCase();

        if (sub.contains("algebra") || sub.contains("álgebra")) {
            dto.setCompetencia("Resuelve problemas de regularidad, equivalencia y cambio.");
            dto.setDesempeno("Traduce datos y condiciones a expresiones algebraicas y gráficas. Usa estrategias heurísticas para determinar incógnitas y simplificar expresiones y polinomios.");
            dto.setEnfoque("Búsqueda de la excelencia / Orientación al bien común");
        } else if (sub.contains("aritmetica") || sub.contains("aritmética")) {
            dto.setCompetencia("Resuelve problemas de cantidad.");
            dto.setDesempeno("Traduce cantidades a expresiones numéricas. Aplica estrategias y procedimientos de estimación y cálculo con números y operaciones fundamentales.");
            dto.setEnfoque("Búsqueda de la excelencia");
        } else if (sub.contains("trigonometria") || sub.contains("trigonometría")) {
            dto.setCompetencia("Resuelve problemas de forma, movimiento y localización.");
            dto.setDesempeno("Modela características geométricas y angulares mediante razones trigonométricas. Emplea estrategias y fórmulas trigonométricas aplicadas al contexto.");
            dto.setEnfoque("Búsqueda de la excelencia");
        } else if (sub.contains("ciencia")) {
            dto.setCompetencia("Explica el mundo físico basándose en conocimientos sobre los seres vivos, materia y energía, biodiversidad, Tierra y universo.");
            dto.setDesempeno("Comprende y usa conocimientos sobre los seres vivos, materia y energía. Evalúa las implicancias del quehacer científico y tecnológico en el medio ambiente.");
            dto.setEnfoque("Enfoque ambiental");
        } else if (sub.contains("quimica") || sub.contains("química")) {
            dto.setCompetencia("Explica el mundo físico basándose en conocimientos sobre la materia, energía y transformaciones químicas.");
            dto.setDesempeno("Fundamenta la estructura de la materia, enlaces y reacciones químicas. Analiza los cambios y propiedades en procesos experimentales de laboratorio.");
            dto.setEnfoque("Enfoque ambiental / Científico y tecnológico");
        } else if (sub.contains("fisica") || sub.contains("física")) {
            dto.setCompetencia("Explica el mundo físico basándose en conocimientos sobre los fenómenos físicos, materia y energía.");
            dto.setDesempeno("Aplica conceptos de cinemática, dinámica y energía para predecir y explicar fenómenos físicos del entorno y resolver problemas prácticos con rigor.");
            dto.setEnfoque("Búsqueda de la excelencia / Científico y tecnológico");
        } else {
            dto.setCompetencia("Construye aprendizajes significativos en el área correspondiente.");
            dto.setDesempeno("Aplica conocimientos disciplinares para resolver situaciones problemáticas de su contexto escolar y cotidiano.");
            dto.setEnfoque("Búsqueda de la excelencia");
        }

        return dto;
    }

    private String normalizarGrado(String grado) {
        if (grado == null) return "I Secundaria";
        String g = grado.trim().toLowerCase();
        if (g.contains("5") || g.contains("quinto")) return "5to primaria";
        if (g.contains("6") || g.contains("sexto")) return "6to primaria";
        if (g.contains("iii") || g.contains("3")) return "III nivel";
        if (g.contains("ii") || g.contains("2")) return "II nivel";
        if (g.contains("i") || g.contains("1")) return "I nivel";
        return grado;
    }

    private String determinarNivel(String grado) {
        if (grado == null) return "Secundaria";
        String g = grado.toLowerCase();
        if (g.contains("primaria") || g.contains("5to") || g.contains("6to")) {
            return "Primaria";
        }
        return "Secundaria";
    }

    private String determinarArea(String subarea) {
        if (subarea == null) return "Matemática";
        String s = subarea.toLowerCase();
        if (s.contains("ciencia") || s.contains("quimica") || s.contains("química") || s.contains("fisica") || s.contains("física")) {
            return "Ciencia y Tecnología";
        }
        return "Matemática";
    }

    private String abreviarBimestre(String bim) {
        if (bim == null) return "I BIM";
        String b = bim.toUpperCase();
        if (b.contains("IV") || b.contains("4")) return "IV BIM";
        if (b.contains("III") || b.contains("3")) return "III BIM";
        if (b.contains("II") || b.contains("2")) return "II BIM";
        if (b.contains("I") || b.contains("1")) return "I BIM";
        return bim;
    }

    private String abreviarUnidad(String unidad) {
        if (unidad == null) return "1RA UNID";
        String u = unidad.toUpperCase();
        if (u.contains("8") || u.contains("8VA")) return "8VA UNID";
        if (u.contains("7") || u.contains("7MA")) return "7MA UNID";
        if (u.contains("6") || u.contains("6TA")) return "6TA UNID";
        if (u.contains("5") || u.contains("5TA")) return "5TA UNID";
        if (u.contains("4") || u.contains("4TA")) return "4TA UNID";
        if (u.contains("3") || u.contains("3RA")) return "3RA UNID";
        if (u.contains("2") || u.contains("2DA")) return "2DA UNID";
        if (u.contains("1") || u.contains("1RA")) return "1RA UNID";
        return unidad;
    }

    private int calcularOffsetDia(String dia) {
        if (dia == null) return 0;
        return switch (dia.trim().toLowerCase()) {
            case "lunes" -> 0;
            case "martes" -> 1;
            case "miércoles", "miercoles" -> 2;
            case "jueves" -> 3;
            case "viernes" -> 4;
            default -> 0;
        };
    }

    private String calcularFechaDia(String fechaInicioStr, int offsetDias) {
        if (fechaInicioStr == null || fechaInicioStr.isBlank()) {
            return "Por definir";
        }
        try {
            LocalDate fechaBase = LocalDate.parse(fechaInicioStr.trim());
            LocalDate fechaDia = fechaBase.plusDays(offsetDias);
            return fechaDia.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (Exception e) {
            return fechaInicioStr;
        }
    }

    private static class SlotHorario {
        final String dia;
        final String subarea;
        final String grado;
        final int offsetDias;
        final int periodo;

        SlotHorario(String dia, String subarea, String grado, int offsetDias, int periodo) {
            this.dia = dia;
            this.subarea = subarea;
            this.grado = grado;
            this.offsetDias = offsetDias;
            this.periodo = periodo;
        }
    }
}