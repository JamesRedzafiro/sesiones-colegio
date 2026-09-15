package com.sesiones.web.schedule.entity;

import com.sesiones.web.academic.entity.Docente;
import com.sesiones.web.academic.entity.Subarea;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "horario_detalles")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HorarioDetalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "horario_periodo_id", nullable = false)
    private HorarioPeriodo horarioPeriodo;

    @Column(nullable = false)
    private String docente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "docente_id")
    private Docente docenteRef;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subarea_id", nullable = false)
    private Subarea subarea;

    @Column(nullable = false)
    private String grado; 

    @Column(nullable = false)
    private String dia; 

    @Column(nullable = false)
    private Integer periodo; 

    @Column(nullable = false)
    private Integer horasPedagogicas; 
}
