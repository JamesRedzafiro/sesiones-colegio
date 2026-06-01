package com.sesiones.web.schedule.entity;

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
    private String docente; // "James Piñas"

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subarea_id", nullable = false)
    private Subarea subarea;

    @Column(nullable = false)
    private String grado; // "1° Secundaria", "2° Primaria", etc.

    @Column(nullable = false)
    private String dia; // "Lunes", "Martes", etc.

    @Column(nullable = false)
    private Integer periodo; // 1, 2, 3, 4, 5 (número de período en el día)

    @Column(nullable = false)
    private Integer horasPedagogicas; // 1, 2, 3, etc.
}
