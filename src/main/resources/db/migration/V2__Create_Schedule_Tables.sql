CREATE TABLE horario_periodos (
    id BIGSERIAL PRIMARY KEY,
    anio INTEGER NOT NULL,
    periodo VARCHAR(100) NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    UNIQUE(anio, periodo)
);

CREATE TABLE horario_detalles (
    id BIGSERIAL PRIMARY KEY,
    horario_periodo_id BIGINT NOT NULL,
    docente VARCHAR(255) NOT NULL,
    subarea_id BIGINT NOT NULL,
    grado VARCHAR(100) NOT NULL,
    dia VARCHAR(50) NOT NULL,
    periodo INTEGER NOT NULL,
    horas_pedagogicas INTEGER NOT NULL,
    FOREIGN KEY (horario_periodo_id) REFERENCES horario_periodos(id) ON DELETE CASCADE,
    FOREIGN KEY (subarea_id) REFERENCES subareas(id) ON DELETE RESTRICT
);

CREATE INDEX idx_horario_detalles_periodo ON horario_detalles(horario_periodo_id);
CREATE INDEX idx_horario_detalles_docente ON horario_detalles(docente);
CREATE INDEX idx_horario_detalles_grado ON horario_detalles(grado);

