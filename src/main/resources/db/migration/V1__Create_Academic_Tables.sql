

CREATE TABLE areas (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE subareas (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    area_id BIGINT NOT NULL,
    FOREIGN KEY (area_id) REFERENCES areas(id) ON DELETE CASCADE,
    UNIQUE(nombre, area_id)
);

CREATE TABLE temas (
    id BIGSERIAL PRIMARY KEY,
    numero_semana INTEGER NOT NULL,
    descripcion VARCHAR(500) NOT NULL,
    grado VARCHAR(20) NOT NULL,
    extra VARCHAR(255),
    subarea_id BIGINT NOT NULL,
    FOREIGN KEY (subarea_id) REFERENCES subareas(id) ON DELETE CASCADE
);

CREATE TABLE propositos (
    id BIGSERIAL PRIMARY KEY,
    competencia VARCHAR(500) NOT NULL,
    desempeno VARCHAR(500) NOT NULL,
    enfoque VARCHAR(500) NOT NULL,
    subarea_id BIGINT NOT NULL,
    FOREIGN KEY (subarea_id) REFERENCES subareas(id) ON DELETE CASCADE,
    UNIQUE(subarea_id)
);
