package com.sesiones.web.sessionplan.dto.temarioDTO;

import java.util.List;
import lombok.Data;

@Data
public class TemarioJsonDTO {
    private String area;
    private String subarea;
    private String nivel;
    private String grado;
    private String docente;
    private String tiempoDefault;
    private List<SemanaJsonDTO> semanas;
}
