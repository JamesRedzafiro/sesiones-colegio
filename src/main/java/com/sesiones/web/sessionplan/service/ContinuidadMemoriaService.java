package com.sesiones.web.sessionplan.service;

import com.sesiones.web.sessionplan.dto.momentosDTO.MomentosDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Servicio en memoria que gestiona la continuidad pedagógica de temas repetidos o divididos
 * en 2 o 3 sesiones a lo largo de los diferentes grados o días de la semana.
 */
@Service
public class ContinuidadMemoriaService {

    private static final Logger logger = LoggerFactory.getLogger(ContinuidadMemoriaService.class);

    // Clave: docenteId_semana_subareaNorm_temaNorm -> MemoriaTema
    private final Map<String, MemoriaTema> memoria = new ConcurrentHashMap<>();

    public static class MemoriaTema {
        private final String subarea;
        private final String tema;
        private final int totalPartes;
        // parte (1, 2, 3...) -> RegistroParte
        private final Map<Integer, RegistroParte> partes = new ConcurrentHashMap<>();

        public MemoriaTema(String subarea, String tema, int totalPartes) {
            this.subarea = subarea;
            this.tema = tema;
            this.totalPartes = totalPartes;
        }

        public Map<Integer, RegistroParte> getPartes() {
            return partes;
        }

        public int getTotalPartes() {
            return totalPartes;
        }
    }

    public static class RegistroParte {
        private final int parte;
        private final String grado;
        private final String nivel;
        private final String resumen;
        private final String desarrolloTexto;

        public RegistroParte(int parte, String grado, String nivel, String resumen, String desarrolloTexto) {
            this.parte = parte;
            this.grado = grado;
            this.nivel = nivel;
            this.resumen = resumen;
            this.desarrolloTexto = desarrolloTexto;
        }

        public int getParte() { return parte; }
        public String getGrado() { return grado; }
        public String getNivel() { return nivel; }
        public String getResumen() { return resumen; }
        public String getDesarrolloTexto() { return desarrolloTexto; }
    }

    public String generarClave(Long docenteId, int numeroSemana, String subarea, String tema) {
        long docId = docenteId != null ? docenteId : 1L;
        return (docId + "_" + numeroSemana + "_" + normalizarTexto(subarea) + "_" + normalizarTexto(tema)).toLowerCase();
    }

    /**
     * Registra en memoria lo avanzado en una parte específica de una clase.
     */
    public void registrarParte(Long docenteId, int numeroSemana, String subarea, String tema,
                               int parteActual, int totalPartes, String grado, String nivel,
                               MomentosDTO momentos, String resumenContinuidad) {
        String clave = generarClave(docenteId, numeroSemana, subarea, tema);
        MemoriaTema mt = memoria.computeIfAbsent(clave, k -> new MemoriaTema(subarea, tema, totalPartes));

        String resumen = resumenContinuidad;
        if (resumen == null || resumen.isBlank()) {
            resumen = (momentos != null) ? extraerResumenDeHtml(momentos.getDesarrolloDesc()) : "Contenido disciplinar avanzado.";
        }

        String texto = (momentos != null) ? extraerTextoPlano(momentos.getDesarrolloDesc()) : "";

        RegistroParte registro = new RegistroParte(
                parteActual,
                grado,
                nivel,
                resumen,
                texto
        );
        mt.getPartes().put(parteActual, registro);
        logger.info("Memoria de continuidad guardada: Parte {}/{} para '{}' ({}) - Clave: {}", 
                parteActual, totalPartes, tema, grado, clave);
    }

    /**
     * Obtiene el resumen de lo avanzado en las partes previas para que la siguiente parte
     * continúe el tema sin repetir conceptos ni definiciones.
     */
    public String obtenerContextoPrevio(Long docenteId, int numeroSemana, String subarea, String tema, int parteActual) {
        if (parteActual <= 1) {
            return "";
        }
        String clave = generarClave(docenteId, numeroSemana, subarea, tema);
        MemoriaTema mt = memoria.get(clave);
        if (mt == null || mt.getPartes().isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("HISTORIAL DE LO AVANZADO EN PARTES PREVIAS:\n");
        for (int p = 1; p < parteActual; p++) {
            RegistroParte reg = mt.getPartes().get(p);
            if (reg != null) {
                sb.append(String.format("• Parte %d (%s, %s): %s\n", 
                        reg.getParte(), reg.getGrado(), reg.getNivel(), reg.getResumen()));
            }
        }
        return sb.toString();
    }

    public boolean existeMemoria(Long docenteId, int numeroSemana, String subarea, String tema) {
        String clave = generarClave(docenteId, numeroSemana, subarea, tema);
        return memoria.containsKey(clave);
    }

    public void limpiarMemoria() {
        memoria.clear();
        logger.info("Memoria de continuidad pedagógica limpiada.");
    }

    public String normalizarTexto(String texto) {
        if (texto == null) return "";
        return texto.trim().toLowerCase()
                .replaceAll("[áàä]", "a")
                .replaceAll("[éèë]", "e")
                .replaceAll("[íìï]", "i")
                .replaceAll("[óòö]", "o")
                .replaceAll("[úùü]", "u")
                .replaceAll("[^a-z0-9]", "");
    }

    private String extraerTextoPlano(String html) {
        if (html == null) return "";
        return html.replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ").trim();
    }

    private String extraerResumenDeHtml(String html) {
        if (html == null) return "Contenido teórico y práctico desarrollado.";
        String texto = extraerTextoPlano(html);
        if (texto.length() > 220) {
            return texto.substring(0, 217) + "...";
        }
        return texto;
    }
}
