package com.sesiones.web.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sesiones.web.ai.dto.GeminiMomentosResponse;
import com.sesiones.web.sessionplan.dto.momentosDTO.MomentosDTO;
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

    // Cache para evitar llamadas repetidas a la API con el mismo tema y grado
    private final Map<String, MomentosDTO> cache = new ConcurrentHashMap<>();

    public GeminiService(
            @Value("${gemini.api.key:}") String apiKey,
            @Value("${gemini.model:gemini-3.1-flash-lite}") String model,
            ObjectMapper objectMapper) {
        
        // Permite leer de variable de entorno GEMINI_API_KEY si está presente
        String envKey = System.getenv("GEMINI_API_KEY");
        if (envKey != null && !envKey.isBlank()) {
            this.apiKey = envKey.trim();
        } else {
            this.apiKey = apiKey != null ? apiKey.trim() : "";
        }

        this.model = model != null && !model.isBlank() ? model.trim() : "gemini-3.6-flash";
        this.objectMapper = objectMapper.copy()
                .configure(com.fasterxml.jackson.core.json.JsonReadFeature.ALLOW_BACKSLASH_ESCAPING_ANY_CHARACTER.mappedFeature(), true)
                .configure(com.fasterxml.jackson.core.json.JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS.mappedFeature(), true);
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();

        logger.info("GeminiService initialized with model: {}, apiKey configured: {}", 
                this.model, (!this.apiKey.isEmpty()));
    }

    public MomentosDTO generarMomentos(String area, String subarea, String grado, String nivel, String tema, int totalMinutos) {
        String cacheKey = (subarea + "_" + grado + "_" + tema).toLowerCase();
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

        // Si no hay API key o el tema es nulo/vacío, retornar plantilla pedagógica de respaldo
        if (apiKey.isBlank() || tema == null || tema.isBlank() || tema.toLowerCase().contains("no asignado")) {
            return crearMomentosRespaldo(subarea, grado, tema, inicioTiempoStr, desarrolloTiempoStr, cierreTiempoStr);
        }

        try {
            MomentosDTO momentos = llamarGeminiApi(area, subarea, grado, nivel, tema, inicioTiempoStr, desarrolloTiempoStr, cierreTiempoStr);
            cache.put(cacheKey, momentos);
            return momentos;
        } catch (Exception e) {
            logger.error("Error al generar momentos con Gemini para {}: {}. Usando respaldo.", tema, e.getMessage());
            return crearMomentosRespaldo(subarea, grado, tema, inicioTiempoStr, desarrolloTiempoStr, cierreTiempoStr);
        }
    }

    private MomentosDTO llamarGeminiApi(String area, String subarea, String grado, String nivel, String tema,
                                        String inicioTiempo, String desarrolloTiempo, String cierreTiempo) throws Exception {

        String url = String.format("https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent?key=%s",
                this.model, this.apiKey);

        String prompt = construirPrompt(area, subarea, grado, nivel, tema, inicioTiempo, desarrolloTiempo, cierreTiempo);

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

        return momentos;
    }

    private String construirPrompt(String area, String subarea, String grado, String nivel, String tema,
                                   String tInicio, String tDesarrollo, String tCierre) {
        return String.format(
                "Eres un docente peruano especialista en educación secundaria/primaria, experto en el Currículo Nacional (CNEB).\n" +
                "Elabora los momentos de la sesión de clase pedagógica con las siguientes especificaciones:\n" +
                "- Área: %s\n" +
                "- Subárea / Curso: %s\n" +
                "- Nivel educativo: %s\n" +
                "- Grado: %s\n" +
                "- Tema o Título de la clase: '%s'\n\n" +
                "Requisitos de contenido pedagógico:\n" +
                "1. INICIO (%s): Saludo y acuerdos de convivencia. Motivación vinculada a la vida cotidiana. Recojo de saberes previos y conflicto cognitivo mediante preguntas desafiantes. Presentación del propósito de aprendizaje.\n" +
                "2. DESARROLLO (%s): Gestión y acompañamiento de los aprendizajes. Construcción del conocimiento, explicación clara de conceptos clave y propiedades con ejemplos detallados paso a paso. Actividades prácticas y resolución de ejercicios aplicados de menor a mayor complejidad.\n" +
                "3. CIERRE (%s): Preguntas de metacognición (¿Qué aprendimos hoy?, ¿Qué dificultades tuvimos y cómo las superamos?, ¿En qué situaciones cotidianas podemos aplicar lo aprendido?). Breve evaluación formativa o actividad de transferencia.\n\n" +
                "Formato de respuesta: Devuelve estrictamente un objeto JSON con las claves \"inicio\", \"desarrollo\" y \"cierre\".\n" +
                "Usa formato HTML básico (<p>, <ul>, <li>, <strong>) dentro de cada valor para que se visualice ordenado en tablas de informe impreso.\n" +
                "No utilices barras invertidas ni comandos LaTeX (como \\cdot o \\frac). Usa texto natural y símbolos matemáticos legibles (como •, ×, ÷, x²).",
                area, subarea, nivel, grado, tema, tInicio, tDesarrollo, tCierre
        );
    }

    private MomentosDTO crearMomentosRespaldo(String subarea, String grado, String tema,
                                              String tInicio, String tDesarrollo, String tCierre) {
        String safeTema = (tema != null && !tema.isBlank()) ? tema : "Contenido programático";
        MomentosDTO m = new MomentosDTO();
        m.setInicioTiempo(tInicio);
        m.setDesarrolloTiempo(tDesarrollo);
        m.setCierreTiempo(tCierre);

        m.setInicioDesc(
                "<p><strong>Motivación y Acuerdos:</strong> Saludo cordial a los estudiantes de " + grado + " y establecimiento de las normas de convivencia.</p>" +
                "<p><strong>Saberes previos y Conflicto cognitivo:</strong> Se plantea una situación problemática cotidiana relacionada con <em>" + safeTema + "</em>.</p>" +
                "<p><strong>Propósito:</strong> Comprender y aplicar los principios fundamentales de " + safeTema + " en situaciones prácticas.</p>"
        );

        m.setDesarrolloDesc(
                "<p><strong>Gestión y Acompañamiento:</strong></p>" +
                "<ul>" +
                "<li>Explicación teórica interactiva y definición de los conceptos clave de " + safeTema + ".</li>" +
                "<li>Resolución modelada de ejemplos tipo en la pizarra con participación activa de los alumnos.</li>" +
                "<li>Práctica guiada: los estudiantes resuelven una ficha de aplicación en parejas o individualmente.</li>" +
                "<li>Retroalimentación oportuna y aclaración de dudas comunes detectadas durante la actividad.</li>" +
                "</ul>"
        );

        m.setCierreDesc(
                "<p><strong>Metacognición y Evaluación:</strong></p>" +
                "<ul>" +
                "<li>¿Qué hemos aprendido hoy sobre " + safeTema + "?</li>" +
                "<li>¿Qué estrategias nos ayudaron a comprender mejor los ejercicios?</li>" +
                "<li>¿Cómo podemos aplicar este conocimiento en situaciones de la vida real?</li>" +
                "</ul>" +
                "<p>Se realiza una breve evaluación formativa y se indica la actividad de extensión.</p>"
        );

        return m;
    }
}
