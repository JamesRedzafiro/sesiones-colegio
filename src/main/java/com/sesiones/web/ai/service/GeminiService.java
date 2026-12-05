package com.sesiones.web.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sesiones.web.ai.dto.GeminiMomentosResponse;
import com.sesiones.web.sessionplan.dto.momentosDTO.MomentosDTO;
import com.sesiones.web.sessionplan.service.ContenidoCurricularPizarraService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class GeminiService {

    private static final Logger logger = LoggerFactory.getLogger(GeminiService.class);

    private final String apiKey;
    private final String model;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    private final ContenidoCurricularPizarraService contenidoCurricularPizarraService;

    // Cache para evitar llamadas repetidas a la API con el mismo tema y grado
    private final Map<String, MomentosDTO> cache = new ConcurrentHashMap<>();

    public GeminiService(
            @Value("${gemini.api.key:}") String apiKey,
            @Value("${gemini.model:gemini-3.8-flash}") String model,
            ObjectMapper objectMapper) {
        this(apiKey, model, objectMapper, new ContenidoCurricularPizarraService());
    }

    @org.springframework.beans.factory.annotation.Autowired
    public GeminiService(
            @Value("${gemini.api.key:}") String apiKey,
            @Value("${gemini.model:gemini-3.8-flash}") String model,
            ObjectMapper objectMapper,
            ContenidoCurricularPizarraService contenidoCurricularPizarraService) {
        
        // Permite leer de variable de entorno GEMINI_API_KEY si está presente
        String envKey = System.getenv("GEMINI_API_KEY");
        if (envKey != null && !envKey.isBlank()) {
            this.apiKey = envKey.trim();
        } else {
            this.apiKey = apiKey != null ? apiKey.trim() : "";
        }

        this.model = model != null && !model.isBlank() ? model.trim() : "gemini-3.8-flash";
        this.objectMapper = objectMapper.copy()
                .configure(com.fasterxml.jackson.core.json.JsonReadFeature.ALLOW_BACKSLASH_ESCAPING_ANY_CHARACTER.mappedFeature(), true)
                .configure(com.fasterxml.jackson.core.json.JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS.mappedFeature(), true);
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
        this.contenidoCurricularPizarraService = (contenidoCurricularPizarraService != null)
                ? contenidoCurricularPizarraService
                : new ContenidoCurricularPizarraService();

        logger.info("GeminiService initialized with model: {}, apiKey configured: {}", 
                this.model, (!this.apiKey.isEmpty()));
    }

    public MomentosDTO generarMomentos(String area, String subarea, String grado, String nivel, String tema, int totalMinutos) {
        return generarMomentos(area, subarea, grado, nivel, tema, totalMinutos, 1, 1, "");
    }

    public MomentosDTO generarMomentos(String area, String subarea, String grado, String nivel, String tema, int totalMinutos,
                                       int parteActual, int totalPartes, String contextoPrevio) {
        String cacheKey = (subarea + "_" + grado + "_" + tema + "_p" + parteActual + "de" + totalPartes).toLowerCase();
        if (cache.containsKey(cacheKey)) {
            logger.info("Retrieved Momentos from cache for: {}", cacheKey);
            return cache.get(cacheKey);
        }

        int tiempoInicio = 15;
        int tiempoCierre = 15;
        int tiempoDesarrollo = Math.max(30, totalMinutos - (tiempoInicio + tiempoCierre));

        String inicioTiempoStr = tiempoInicio + " min";
        String desarrolloTiempoStr = tiempoDesarrollo + " min";
        String cierreTiempoStr = tiempoCierre + " min";

        // Si no hay API key o el tema es nulo/vacío, retornar clase de pizarra completa
        if (apiKey.isBlank() || tema == null || tema.isBlank() || tema.toLowerCase().contains("no asignado")) {
            return crearMomentosRespaldo(area, subarea, grado, nivel, tema, inicioTiempoStr, desarrolloTiempoStr, cierreTiempoStr, parteActual, totalPartes);
        }

        try {
            MomentosDTO momentos = llamarGeminiApi(area, subarea, grado, nivel, tema, inicioTiempoStr, desarrolloTiempoStr, cierreTiempoStr,
                    parteActual, totalPartes, contextoPrevio);
            cache.put(cacheKey, momentos);
            return momentos;
        } catch (Exception e) {
            logger.error("Error al generar momentos con Gemini para {}: {}. Usando clase de pizarra de respaldo.", tema, e.getMessage());
            return crearMomentosRespaldo(area, subarea, grado, nivel, tema, inicioTiempoStr, desarrolloTiempoStr, cierreTiempoStr, parteActual, totalPartes);
        }
    }

    private MomentosDTO llamarGeminiApi(String area, String subarea, String grado, String nivel, String tema,
                                        String inicioTiempo, String desarrolloTiempo, String cierreTiempo,
                                        int parteActual, int totalPartes, String contextoPrevio) throws Exception {

        String url = String.format("https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent?key=%s",
                this.model, this.apiKey);

        String prompt = construirPrompt(area, subarea, grado, nivel, tema, inicioTiempo, desarrolloTiempo, cierreTiempo,
                parteActual, totalPartes, contextoPrevio);

        Map<String, Object> part = Map.of("text", prompt);
        Map<String, Object> content = Map.of("parts", List.of(part));
        Map<String, Object> generationConfig = Map.of(
                "responseMimeType", "application/json",
                "temperature", 0.7
        );

        Map<String, Object> payload = Map.of(
                "contents", List.of(content),
                "generationConfig", generationConfig
        );

        String jsonPayload = objectMapper.writeValueAsString(payload);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(25))
                .header("Content-Type", "application/json; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        if (response.statusCode() != 200) {
            throw new RuntimeException("Gemini API respondió con código " + response.statusCode() + ": " + response.body());
        }

        JsonNode rootNode = objectMapper.readTree(response.body());
        JsonNode candidate = rootNode.path("candidates").get(0);
        String textResponse = candidate.path("content").path("parts").get(0).path("text").asText();

        GeminiMomentosResponse geminiResponse = objectMapper.readValue(textResponse, GeminiMomentosResponse.class);

        MomentosDTO momentos = new MomentosDTO();
        momentos.setInicioDesc(geminiResponse.getInicio());
        momentos.setInicioTiempo(inicioTiempo);
        momentos.setDesarrolloDesc(geminiResponse.getDesarrollo());
        momentos.setDesarrolloTiempo(desarrolloTiempo);
        momentos.setCierreDesc(geminiResponse.getCierre());
        momentos.setCierreTiempo(cierreTiempo);
        momentos.setResumenContinuidad(geminiResponse.getResumenContinuidad());

        return momentos;
    }

    private String construirPrompt(String area, String subarea, String grado, String nivel, String tema,
                                   String tInicio, String tDesarrollo, String tCierre,
                                   int parteActual, int totalPartes, String contextoPrevio) {
        StringBuilder sb = new StringBuilder();
        sb.append("Eres un docente peruano especialista de alto nivel en ").append(area)
          .append(" (").append(subarea).append(") para nivel ").append(nivel).append(" (").append(grado)
          .append("), experto en el Currículo Nacional de la Educación Básica (CNEB).\n\n");

        sb.append("DATOS DE LA SESIÓN:\n");
        sb.append("- Área: ").append(area).append("\n");
        sb.append("- Subárea / Curso: ").append(subarea).append("\n");
        sb.append("- Grado: ").append(grado).append("\n");
        sb.append("- Nivel: ").append(nivel).append("\n");
        sb.append("- Tema curricular: '").append(tema).append("'\n\n");

        if (totalPartes > 1) {
            sb.append(String.format("SECUENCIA PEDAGÓGICA Y CONTINUIDAD (PARTE %d DE %d):\n", parteActual, totalPartes));
            sb.append("Esta clase forma parte de una secuencia continua de ").append(totalPartes).append(" sesiones sobre este mismo tema.\n");
            if (contextoPrevio != null && !contextoPrevio.isBlank()) {
                sb.append("LO YA AVANZADO EN PARTES PREVIAS:\n").append(contextoPrevio).append("\n");
                sb.append("ATENCIÓN: NO repitas conceptos, leyes ni definiciones ya abordadas en las partes previas. Construye y avanza directamente sobre lo ya visto.\n\n");
            }

            if (totalPartes == 3) {
                if (parteActual == 1) {
                    sb.append("ENFOQUE PEDAGÓGICO DE LA PARTE 1 (Conceptos, Leyes y Fundamentos):\n");
                    sb.append("- INICIO: Plantea un fenómeno físico/matemático real o situación problemática desafiante que introduzca el tema.\n");
                    sb.append("- DESARROLLO: Desarrolla los conceptos esenciales, definiciones formales, leyes y fórmulas matemáticas clave con rigor disciplinar.\n");
                    sb.append("- CIERRE: Síntesis de las leyes y fórmulas centrales aprendidas.\n\n");
                } else if (parteActual == 2) {
                    sb.append("ENFOQUE PEDAGÓGICO DE LA PARTE 2 (Modelos Matemáticos y Ejemplos de Aplicación):\n");
                    sb.append("- INICIO: Vinculación rápida con la fórmula/concepto de la Parte 1 mediante una pregunta detonante de mayor complejidad.\n");
                    sb.append("- DESARROLLO: Profundización teórica, modelo matemático y resolución paso a paso de 2 a 3 ejemplos modelo con valores numéricos concretos.\n");
                    sb.append("- CIERRE: Verificación de resultados y contrastación de casos prácticos.\n\n");
                } else {
                    sb.append("ENFOQUE PEDAGÓGICO DE LA PARTE 3 (Ejercicios Complejos, Retos y Aplicación Avanzada):\n");
                    sb.append("- INICIO: Presentación directa de un problema o reto de alto nivel (tipo examen de admisión o situación real compleja).\n");
                    sb.append("- DESARROLLO: 100% PRÁCTICO: Batería de 3 a 4 ejercicios y problemas desafiantes resueltos con artificios, análisis y pasos claros. No pierdas tiempo explicando teoría básica.\n");
                    sb.append("- CIERRE: Estrategias heurísticas aprendidas para resolver ejercicios de alta dificultad y reto final.\n\n");
                }
            } else if (totalPartes == 2) {
                if (parteActual == 1) {
                    sb.append("ENFOQUE PEDAGÓGICO DE LA PARTE 1 (Conceptos y Fundamentos):\n");
                    sb.append("- INICIO: Pregunta o caso práctico detonante que despierta curiosidad científica/matemática.\n");
                    sb.append("- DESARROLLO: Conceptos clave, propiedades, fórmulas base y 1 a 2 ejemplos introductorios modelados.\n");
                    sb.append("- CIERRE: Conclusiones y propiedades fundamentales.\n\n");
                } else {
                    sb.append("ENFOQUE PEDAGÓGICO DE LA PARTE 2 (Ejercicios Prácticos y Aplicación):\n");
                    sb.append("- INICIO: Recordatorio directo de la fórmula/propiedad aplicada a un caso de estudio.\n");
                    sb.append("- DESARROLLO: Práctica guiada con resolución detallada de 2 a 3 problemas de nivel intermedio y avanzado, paso a paso con datos numéricos.\n");
                    sb.append("- CIERRE: Reto de aplicación para consolidar el tema.\n\n");
                }
            }
        }

        sb.append("REGLAS ESTRICTAS DE REDACCIÓN (CRÍTICO - CLASE COMPLETA PARA COPIAR EN LA PIZARRA):\n");
        sb.append("1. CONTENIDO 100% COMPLETO LISTO PARA LA PIZARRA:\n");
        sb.append("   - El docente copiará esta clase directamente en la pizarra; NO asumas que el docente buscará ejercicios o teoría de otro lado.\n");
        sb.append("   - DESARROLLO DEBE INCLUIR OBLIGATORIAMENTE:\n");
        sb.append("     * Marco Teórico y Definición Formal completa con rigor disciplinar.\n");
        sb.append("     * Fórmulas y Ecuaciones exactas con descripción de variables y unidades SI.\n");
        sb.append("     * Mínimo 2 a 3 PROBLEMAS MODELO RESUELTOS EN PIZARRA PASO A PASO con enunciados completos, datos numéricos concretos, procedimiento algebraico detallado y respuesta final resaltada.\n");
        sb.append("     * Ejercicios de práctica para los alumnos con su respectiva clave de respuesta.\n");
        sb.append("   - PROHIBIDO TEXTO DE RELLENO O METADESCRIPCIONES: No uses frases vacías como 'El docente explica la fórmula', 'Se deduce la ley', 'Ejemplo modelo ilustrativo', 'saluda amablemente', 'normas de convivencia', 'saberes previos'. Escribe el texto exacto de la materia académica.\n\n");
        sb.append("2. EXTENSIÓN Y FORMATO IMPRESO EN 1 HOJA A4:\n");
        sb.append("   - La sesión debe ser sustancial y ocupar adecuadamente el espacio de una hoja A4 sin desbordarse a una segunda página.\n");
        sb.append("   - INICIO (").append(tInicio).append("): Plantea directamente la situación problemática real o pregunta detonante con datos concretos.\n");
        sb.append("   - DESARROLLO (").append(tDesarrollo).append("): Teoría formal, fórmulas exactas y problemas resueltos paso a paso en pizarra con números.\n");
        sb.append("   - CIERRE (").append(tCierre).append("): Síntesis de fórmulas clave y reto final con solución.\n\n");
        sb.append("3. FORMATO DE RESPUESTA:\n");
        sb.append("   - Devuelve EXCLUSIVAMENTE un JSON válido con las claves:\n");
        sb.append("     * \"inicio\": contenido HTML con <p>, <strong>, <ul>, <li>.\n");
        sb.append("     * \"desarrollo\": contenido HTML con <p>, <strong>, <ul>, <li>, <code>.\n");
        sb.append("     * \"cierre\": contenido HTML con <p>, <strong>, <ul>, <li>.\n");
        sb.append("     * \"resumenContinuidad\": texto de 2 líneas resumiendo las fórmulas y conceptos clave cubiertos en esta sesión para la memoria de la siguiente clase.\n");
        sb.append("   - NO uses comandos LaTeX crudos como \\cdot, \\frac o \\textbf. Usa texto y caracteres estándar legibles como ×, ÷, x², •, Δ, →.\n");

        return sb.toString();
    }

    private MomentosDTO crearMomentosRespaldo(String area, String subarea, String grado, String nivel, String tema,
                                              String tInicio, String tDesarrollo, String tCierre,
                                              int parteActual, int totalPartes) {
        MomentosDTO dto = contenidoCurricularPizarraService.generarClasePizarra(
                area, subarea, grado, nivel, tema,
                tInicio, tDesarrollo, tCierre,
                parteActual, totalPartes
        );

        String resumen = extraerResumenDeClase(dto.getDesarrolloDesc(), tema);
        dto.setResumenContinuidad(resumen);
        return dto;
    }

    private String extraerResumenDeClase(String desarrolloHtml, String tema) {
        if (desarrolloHtml == null || desarrolloHtml.isBlank()) {
            return "Contenido disciplinar y práctica desarrollada de " + tema;
        }
        String texto = desarrolloHtml.replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ").trim();
        return texto.length() > 180 ? texto.substring(0, 180) + "..." : texto;
    }
}
