package com.sesiones.web.schedule.entity;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "horario_periodos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HorarioPeriodo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer anio; // 2026, 2027, etc.

    @Column(nullable = false)
    private String periodo; // "I Trimestre", "Bimestre 1", etc.

    @Column(nullable = false)
    private LocalDate fechaInicio;

    @Column(nullable = false)
    private LocalDate fechaFin;

    @OneToMany(mappedBy = "horarioPeriodo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HorarioDetalle> detalles;
}
