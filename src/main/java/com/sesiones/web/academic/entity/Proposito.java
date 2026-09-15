package com.sesiones.web.academic.entity;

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
@Table(name = "propositos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Proposito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "docente_id")
    private Docente docente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subarea_id", nullable = false)
    private Subarea subarea;

    @Column(nullable = false, length = 500)
    private String competencia; // "Resuelve problemas de cantidad"

    @Column(nullable = false, length = 500)
    private String desempeno; // "Establece relaciones entre datos..."

    @Column(nullable = false, length = 500)
    private String enfoque; // "Enfoque de resolución de problemas"
}
