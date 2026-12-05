package com.sesiones.web.academic.services;

import com.sesiones.web.academic.entity.Area;
import com.sesiones.web.academic.entity.Docente;
import com.sesiones.web.academic.entity.DocenteTema;
import com.sesiones.web.academic.entity.Subarea;
import com.sesiones.web.academic.repository.AreaRepository;
import com.sesiones.web.academic.repository.DocenteRepository;
import com.sesiones.web.academic.repository.DocenteTemaRepository;
import com.sesiones.web.academic.repository.SubareaRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SyllabusExcelParserService {

    private static final Logger logger = LoggerFactory.getLogger(SyllabusExcelParserService.class);

    private final DocenteRepository docenteRepository;
    private final AreaRepository areaRepository;
    private final SubareaRepository subareaRepository;
    private final DocenteTemaRepository docenteTemaRepository;

    @Transactional
    public ResultadoImportacion importarDesdeExcel(MultipartFile archivo, Long docenteIdDestino) throws Exception {
        try (InputStream is = archivo.getInputStream()) {
            return procesarLibroExcel(is, docenteIdDestino);
        }
    }

    @Transactional
    public ResultadoImportacion importarDesdeStream(InputStream inputStream, Long docenteIdDestino) throws Exception {
        return procesarLibroExcel(inputStream, docenteIdDestino);
    }

    private ResultadoImportacion procesarLibroExcel(InputStream is, Long docenteIdDestino) throws Exception {
        Workbook workbook = new XSSFWorkbook(is);
        ResultadoImportacion res = new ResultadoImportacion();
        int totalTemas = 0;
        List<String> cursosList = new ArrayList<>();

        // Docente destino (si se especificó en la llamada)
        Docente docenteDestino = null;
        if (docenteIdDestino != null) {
            docenteDestino = docenteRepository.findById(docenteIdDestino).orElse(null);
        }

        int numHojas = workbook.getNumberOfSheets();
        logger.info("Procesando libro Excel con {} hojas", numHojas);

        for (int i = 0; i < numHojas; i++) {
            Sheet sheet = workbook.getSheetAt(i);
            if (sheet.getLastRowNum() < 13) {
                // Hoja vacía o sin estructura de syllabus
                continue;
            }

            // Metadatos de la hoja (Filas 8 y 10, índices 7 y 9 en POI)
            String docEnHoja = getCellValueAsString(sheet, 7, 4); // Fila 8, Col E
            String areaEnHoja = getCellValueAsString(sheet, 7, 13); // Fila 8, Col N
            String nivelEnHoja = getCellValueAsString(sheet, 9, 4); // Fila 10, Col E
            String gradoEnHoja = getCellValueAsString(sheet, 9, 7); // Fila 10, Col H
            String cursoEnHoja = getCellValueAsString(sheet, 9, 13); // Fila 10, Col N

            if (cursoEnHoja == null || cursoEnHoja.isBlank()) {
                cursoEnHoja = sheet.getSheetName();
            }

            // Si la hoja no tiene docente ni curso reconocible, saltar
            if ((docEnHoja == null || docEnHoja.isBlank()) && (cursoEnHoja == null || cursoEnHoja.isBlank())) {
                continue;
            }

            // 1. Determinar Docente
            Docente docente = docenteDestino;
            if (docente == null) {
                String nombreLimpio = docEnHoja != null ? docEnHoja.trim() : "Docente";
                if (!nombreLimpio.toLowerCase().startsWith("prof.")) {
                    nombreLimpio = "Prof. " + nombreLimpio;
                }
                final String searchName = nombreLimpio;
                docente = docenteRepository.findByNombreIgnoreCase(searchName)
                        .orElseGet(() -> {
                            Docente nuevo = new Docente(searchName, areaEnHoja != null ? areaEnHoja.trim() : "General");
                            return docenteRepository.save(nuevo);
                        });
                if (docenteDestino == null) {
                    docenteDestino = docente; // Usar el mismo para las siguientes hojas del libro
                }
            }

            res.setDocenteNombre(docente.getNombre());
            res.setDocenteId(docente.getId());

            // 2. Determinar o Crear Área y Subárea
            String nombreSubarea = normalizarNombreCurso(cursoEnHoja);
            String nombreArea = determinarAreaParaSubarea(nombreSubarea, areaEnHoja);
            
            Area area = areaRepository.findByNombreIgnoreCase(nombreArea)
                    .orElseGet(() -> {
                        Area nuevaArea = new Area();
                        nuevaArea.setNombre(nombreArea);
                        return areaRepository.save(nuevaArea);
                    });

            Area finalArea = area;
            Subarea subarea = subareaRepository.findByNombreIgnoreCase(nombreSubarea)
                    .orElseGet(() -> {
                        Subarea nuevaSub = new Subarea();
                        nuevaSub.setNombre(nombreSubarea);
                        nuevaSub.setArea(finalArea);
                        return subareaRepository.save(nuevaSub);
                    });

            String gradoNormalizado = normalizarGrado(gradoEnHoja, nivelEnHoja);

            // 3. Procesar las semanas y temas (Filas 14 en adelante, índice 13 en POI)
            int temasEnHoja = 0;
            for (int r = 13; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                String semanaStr = getCellValueAsString(row, 4); // Col E (Nº S1, S2...)
                if (semanaStr == null || !semanaStr.trim().toUpperCase().startsWith("S")) {
                    continue;
                }

                Integer numSemana = extraerNumeroSemana(semanaStr);
                if (numSemana == null) continue;

                String temaStr = getCellValueAsString(row, 12); // Col M (Temario)
                if (temaStr == null || temaStr.trim().isBlank() || temaStr.equalsIgnoreCase("null")) {
                    continue;
                }

                String acotacion = getCellValueAsString(row, 14); // Col O (Acotaciones)

                // Guardar o actualizar DocenteTema
                DocenteTema dt = docenteTemaRepository.findByDocenteIdAndSubareaIdAndGradoAndNumeroSemana(
                        docente.getId(), subarea.getId(), gradoNormalizado, numSemana)
                        .orElse(new DocenteTema());

                dt.setDocente(docente);
                dt.setSubarea(subarea);
                dt.setGrado(gradoNormalizado);
                dt.setNumeroSemana(numSemana);
                dt.setTema(temaStr.trim());
                dt.setAcotacion(acotacion != null && !acotacion.isBlank() ? acotacion.trim() : null);

                docenteTemaRepository.save(dt);
                temasEnHoja++;
                totalTemas++;
            }

            if (temasEnHoja > 0) {
                String etiquetaCurso = subarea.getNombre() + " (" + gradoNormalizado + ") - " + temasEnHoja + " temas";
                cursosList.add(etiquetaCurso);
                logger.info("Hoja '{}': Importados {} temas para curso '{}' grado '{}'", 
                        sheet.getSheetName(), temasEnHoja, subarea.getNombre(), gradoNormalizado);
            }
        }

        res.setTotalCursos(cursosList.size());
        res.setTotalTemas(totalTemas);
        res.setCursos(cursosList);

        return res;
    }

    private String getCellValueAsString(Sheet sheet, int rowIdx, int colIdx) {
        Row row = sheet.getRow(rowIdx);
        if (row == null) return null;
        return getCellValueAsString(row, colIdx);
    }

    private String getCellValueAsString(Row row, int colIdx) {
        Cell cell = row.getCell(colIdx);
        if (cell == null) return null;
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> {
                double val = cell.getNumericCellValue();
                if (val == Math.floor(val)) {
                    yield String.valueOf((long) val);
                } else {
                    yield String.valueOf(val);
                }
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> {
                try {
                    yield cell.getStringCellValue();
                } catch (Exception e) {
                    yield String.valueOf(cell.getNumericCellValue());
                }
            }
            default -> null;
        };
    }

    private Integer extraerNumeroSemana(String semStr) {
        try {
            String digits = semStr.replaceAll("[^0-9]", "");
            if (!digits.isBlank()) {
                return Integer.parseInt(digits);
            }
        } catch (Exception ignored) {}
        return null;
    }

    private String normalizarNombreCurso(String curso) {
        if (curso == null) return "Curso General";
        String c = curso.trim();
        // Capitalización limpia estándar
        if (c.equalsIgnoreCase("COMUNICACION") || c.equalsIgnoreCase("COMUNICACIÓN")) return "Comunicación";
        if (c.equalsIgnoreCase("RAZONAMIENTO VERBAL") || c.equalsIgnoreCase("RAZ. VERBAL")) return "Razonamiento Verbal";
        if (c.equalsIgnoreCase("PLAN LECTOR")) return "Plan Lector";
        if (c.equalsIgnoreCase("ORTOGRAFIA") || c.equalsIgnoreCase("ORTOGRAFÍA")) return "Ortografía";
        if (c.equalsIgnoreCase("MATEMATICA") || c.equalsIgnoreCase("MATEMÁTICA")) return "Matemática";
        if (c.equalsIgnoreCase("RAZ. MATEMATICO") || c.equalsIgnoreCase("RAZONAMIENTO MATEMATICO") || c.equalsIgnoreCase("RAZONAMIENTO MATEMÁTICO")) return "Razonamiento Matemático";
        if (c.equalsIgnoreCase("PERSONAL SOCIAL")) return "Personal Social";
        if (c.equalsIgnoreCase("CIENCIA Y TECNOLOGIA") || c.equalsIgnoreCase("CIENCIA Y TECNOLOGÍA")) return "Ciencia y Tecnología";
        if (c.equalsIgnoreCase("RELIGION") || c.equalsIgnoreCase("RELIGIN") || c.equalsIgnoreCase("RELIGIÓN")) return "Religión";
        if (c.equalsIgnoreCase("EDUCACION FISICA") || c.equalsIgnoreCase("EDUCACIN FSICA") || c.equalsIgnoreCase("EDUCACIÓN FÍSICA")) return "Educación Física";
        if (c.equalsIgnoreCase("ARTE Y CULTURA")) return "Arte y Cultura";
        return c;
    }

    private String determinarAreaParaSubarea(String subarea, String areaRaw) {
        if (areaRaw != null && !areaRaw.isBlank() && !areaRaw.contains("")) {
            String a = areaRaw.trim();
            if (a.equalsIgnoreCase("COMINICACION") || a.equalsIgnoreCase("COMUNICACION") || a.equalsIgnoreCase("COMUNICACIÓN")) {
                return "Comunicación";
            }
            return a;
        }

        String s = subarea.toLowerCase();
        if (s.contains("comunicaci") || s.contains("verbal") || s.contains("lector") || s.contains("ortograf")) {
            return "Comunicación";
        }
        if (s.contains("matem") || s.contains("algebra") || s.contains("álgebra") || s.contains("aritmet") || s.contains("trigonomet") || s.contains("geomet")) {
            return "Matemática";
        }
        if (s.contains("ciencia") || s.contains("quim") || s.contains("fisic")) {
            return "Ciencia y Tecnología";
        }
        if (s.contains("personal") || s.contains("social") || s.contains("historia") || s.contains("ciudadan")) {
            return "Personal Social";
        }
        if (s.contains("religi")) {
            return "Educación Religiosa";
        }
        if (s.contains("fisica") || s.contains("física") || s.contains("deporte")) {
            return "Educación Física";
        }
        if (s.contains("arte") || s.contains("cultura") || s.contains("musica") || s.contains("música")) {
            return "Arte y Cultura";
        }
        return "Área General";
    }

    private String normalizarGrado(String gradoRaw, String nivelRaw) {
        if (gradoRaw == null || gradoRaw.isBlank()) {
            return "1ro primaria";
        }
        String g = gradoRaw.trim().toLowerCase();
        if (g.contains("1") || g.contains("primero") || g.contains("1ero") || g.contains("1er")) {
            return "1ro primaria";
        }
        if (g.contains("2") || g.contains("segundo") || g.contains("2do")) {
            return "2do primaria";
        }
        if (g.contains("3") || g.contains("tercero") || g.contains("3ro") || g.contains("3er")) {
            return "3ro primaria";
        }
        if (g.contains("4") || g.contains("cuarto") || g.contains("4to")) {
            return "4to primaria";
        }
        if (g.contains("5") || g.contains("quinto") || g.contains("5to")) {
            return "5to primaria";
        }
        if (g.contains("6") || g.contains("sexto") || g.contains("6to")) {
            return "6to primaria";
        }
        if (g.contains("iii") || g.contains("3ro sec")) {
            return "III nivel";
        }
        if (g.contains("ii") || g.contains("2do sec")) {
            return "II nivel";
        }
        if (g.contains("i") || g.contains("1ro sec")) {
            return "I nivel";
        }
        return gradoRaw.trim();
    }

    @Data
    public static class ResultadoImportacion {
        private Long docenteId;
        private String docenteNombre;
        private int totalCursos;
        private int totalTemas;
        private List<String> cursos = new ArrayList<>();
    }
}
