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
@Table(name = "temas")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Tema {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer numeroSemana; // 1, 2, 3, ..., 42

    @Column(nullable = false)
    private String descripcion; // "Ecuaciones de Primer Grado"

    @Column(nullable = false)
    private String grado;
    
    @Column(nullable = true)
    private String extra; // "pág. 45" o "Laboratorio 3"

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subarea_id", nullable = false)
    private Subarea subarea;
}
