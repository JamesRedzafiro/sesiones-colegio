package com.sesiones.web.sessionplan.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sesiones.web.sessionplan.dto.temarioDTO.SemanaJsonDTO;
import com.sesiones.web.sessionplan.dto.temarioDTO.TemarioJsonDTO;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TemarioJsonService {

    private static final Logger logger = LoggerFactory.getLogger(TemarioJsonService.class);

    private final ObjectMapper objectMapper;
    private final ResourcePatternResolver resourcePatternResolver;

    private final Map<String, TemarioJsonDTO> temariosCache = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        logger.info("Initializing TemarioJsonService, loading JSON files from classpath:static/temarios/*.json");
        try {
            Resource[] resources = resourcePatternResolver.getResources("classpath:static/temarios/*.json");
            for (Resource resource : resources) {
                String filename = resource.getFilename();
                if (filename != null) {
                    String key = filename.replace(".json", "");
                    TemarioJsonDTO temario = objectMapper.readValue(resource.getInputStream(), TemarioJsonDTO.class);
                    temariosCache.put(key, temario);
                    logger.info("Loaded temario: {} with key: {}", filename, key);
                }
            }
            logger.info("Successfully loaded {} temarios into cache.", temariosCache.size());
        } catch (IOException e) {
            logger.error("Error loading temarios from classpath:static/temarios/", e);
        }
    }

    public TemarioJsonDTO obtenerTemario(String subarea, String grado) {
        String key = generateKey(subarea, grado);
        TemarioJsonDTO temario = temariosCache.get(key);
        if (temario != null) {
            return temario;
        }

        // Fallback: búsqueda por coincidencia parcial en el caché
        String cleanSub = cleanSubarea(subarea);
        String cleanGrd = cleanGrado(grado);
        for (Map.Entry<String, TemarioJsonDTO> entry : temariosCache.entrySet()) {
            String cacheKey = entry.getKey();
            if (cacheKey.startsWith(cleanSub) && cacheKey.endsWith(cleanGrd)) {
                return entry.getValue();
            }
        }

        logger.warn("Temario not found for subarea='{}', grado='{}' (key='{}')", subarea, grado, key);
        return null;
    }

    public SemanaJsonDTO obtenerSemana(String subarea, String grado, int numeroSemana) {
        TemarioJsonDTO temario = obtenerTemario(subarea, grado);
        if (temario != null && temario.getSemanas() != null) {
            String semanaStr = "S" + numeroSemana;
            for (SemanaJsonDTO semana : temario.getSemanas()) {
                if (semanaStr.equalsIgnoreCase(semana.getSemana())) {
                    return semana;
                }
            }
        }
        return null;
    }

    public List<String> obtenerSemanasDisponibles(String subarea, String grado) {
        TemarioJsonDTO temario = obtenerTemario(subarea, grado);
        if (temario != null && temario.getSemanas() != null) {
            return temario.getSemanas().stream()
                    .filter(s -> s.getTema() != null && !s.getTema().trim().isEmpty())
                    .map(SemanaJsonDTO::getSemana)
                    .collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

    public List<TemarioJsonDTO> obtenerTodosLosTemarios() {
        return new ArrayList<>(temariosCache.values());
    }

    public String generateKey(String subarea, String grado) {
        String sub = cleanSubarea(subarea);
        String grd = cleanGrado(grado);
        return sub + "_" + grd;
    }

    private String cleanSubarea(String subarea) {
        if (subarea == null) return "";
        String s = stripAccents(subarea.toLowerCase().trim());
        if (s.contains("ciencia")) return "ciencia";
        if (s.contains("algebra")) return "algebra";
        if (s.contains("aritmetica")) return "aritmetica";
        if (s.contains("trigonometria")) return "trigonometria";
        if (s.contains("quimica")) return "quimica";
        if (s.contains("fisica")) return "fisica";
        if (s.contains("geometria")) return "geometria";
        return s.replaceAll("\\s+", "_");
    }

    private String cleanGrado(String grado) {
        if (grado == null) return "";
        String g = stripAccents(grado.toLowerCase().trim());
        
        // Primaria
        if (g.contains("5") || g.contains("quinto")) return "5to_primaria";
        if (g.contains("6") || g.contains("sexto")) return "6to_primaria";

        // Secundaria
        if (g.contains("iii") || g.contains("3") || g.contains("tercero")) return "3ro_secundaria";
        if (g.contains("ii") || g.contains("2") || g.contains("segundo")) return "2do_secundaria";
        if (g.contains("i") || g.contains("1") || g.contains("primero")) return "1ro_secundaria";

        return g.replaceAll("\\s+", "_");
    }

    private String stripAccents(String input) {
        if (input == null) return "";
        return Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }
}
