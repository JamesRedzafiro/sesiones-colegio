package com.sesiones.web.sessionplan.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.sesiones.web.academic.dto.PropositoDTO;
import com.sesiones.web.academic.entity.Proposito;
import com.sesiones.web.academic.entity.Tema;
import com.sesiones.web.academic.repository.PropositoRepository;
import com.sesiones.web.academic.repository.TemaRepository;
import com.sesiones.web.schedule.entity.HorarioDetalle;
import com.sesiones.web.schedule.repository.HorarioDetalleRepository;
import com.sesiones.web.sessionplan.dto.SesionDTO.SesionDTO;
import com.sesiones.web.sessionplan.dto.semanaDTO.SemanaDTO;
import com.sesiones.web.sessionplan.dto.unidadDTO.DatosDTO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SesionGeneradorService {

    // Inyectamos los repositorios que necesitamos
    private final HorarioDetalleRepository horarioDetalleRepository;
    private final TemaRepository temaRepository;
    private final PropositoRepository propositoRepository;

    public SemanaDTO generarSemana(String docente, Integer numeroSemana, String fechaInicio, String fechaFin) {
        
        // Inicializamos el DTO principal de la semana
        SemanaDTO semana = new SemanaDTO();
        semana.setNumeroSemana(numeroSemana);
        semana.setFechaInicio(fechaInicio);
        semana.setFechaFin(fechaFin);

        // 1. Obtener todos los cursos que dicta el docente en su horario
        List<HorarioDetalle> horarioDocente = horarioDetalleRepository.findByDocente(docente);

        List<SesionDTO> sesionesDeLaSemana = new ArrayList<>();

        // 2. Iterar sobre cada curso (celda del horario) para armar su sesión
        for (HorarioDetalle detalle : horarioDocente) {
            SesionDTO sesion = new SesionDTO();
            sesion.setDia(detalle.getDia()); // Ej: "Lunes"
            sesion.setFecha("Por definir"); // Esto se puede calcular dinámicamente luego

            // 3. Buscar el Título del Tema usando la Subárea, el Grado y la Semana
            List<Tema> temas = temaRepository.findBySubareaIdAndGradoAndNumeroSemana(
                    detalle.getSubarea().getId(),
                    detalle.getGrado(),
                    numeroSemana
            );
            // Si encuentra el tema, toma la descripción; si no, deja un aviso.
            String tituloClase = temas.isEmpty() ? "Tema no asignado en el temario" : temas.get(0).getDescripcion();

            // 4. Buscar el Propósito asociado a esa Subárea
            List<Proposito> propositos = propositoRepository.findBySubareaId(detalle.getSubarea().getId());
            PropositoDTO propositoDTO = new PropositoDTO();
            if (!propositos.isEmpty()) {
                Proposito p = propositos.get(0); // Tomamos el primer propósito registrado
                propositoDTO.setCompetencia(p.getCompetencia());
                propositoDTO.setDesempeno(p.getDesempeno());
                propositoDTO.setEnfoque(p.getEnfoque());
            }

            // 5. Llenar los Datos Informativos (Cuadro 1)
            DatosDTO datos = new DatosDTO();
            // Accedemos a la relación: HorarioDetalle -> Subarea -> Area -> Nombre
            datos.setArea(detalle.getSubarea().getArea().getNombre()); 
            datos.setSubarea(detalle.getSubarea().getNombre());
            datos.setGrado(detalle.getGrado());
            datos.setNivel("Secundaria"); // Aquí puedes quemar el dato o pasarlo como variable
            datos.setBimUnid("Por definir"); 
            datos.setSemana(String.valueOf(numeroSemana));
            
            // Calculamos el tiempo (horas pedagógicas * 45 minutos)
            int tiempoMinutos = detalle.getHorasPedagogicas() * 45;
            datos.setTiempo(tiempoMinutos + " min");
            
            datos.setTitulo(tituloClase);
            datos.setDocente(docente);

            // Empaquetamos todo dentro de la sesión de ese día
            sesion.setDatos(datos);
            sesion.setProposito(propositoDTO);

            sesionesDeLaSemana.add(sesion);
        }

        semana.setSesiones(sesionesDeLaSemana);
        return semana;
    }
}