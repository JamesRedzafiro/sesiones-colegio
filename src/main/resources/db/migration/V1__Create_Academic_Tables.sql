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

-- Seed data: Áreas y Subareas iniciales
INSERT INTO areas (nombre) VALUES ('Matemáticas');
INSERT INTO areas (nombre) VALUES ('Comunicación');
INSERT INTO areas (nombre) VALUES ('Ciencias');

-- Matemáticas
INSERT INTO subareas (nombre, area_id) VALUES ('Álgebra', 1);
INSERT INTO subareas (nombre, area_id) VALUES ('Aritmética', 1);
INSERT INTO subareas (nombre, area_id) VALUES ('Geometría', 1);
INSERT INTO subareas (nombre, area_id) VALUES ('Trigonometría', 1);
INSERT INTO subareas (nombre, area_id) VALUES ('Raz. Mat.', 1);

-- Comunicación
INSERT INTO subareas (nombre, area_id) VALUES ('Gramática', 2);
INSERT INTO subareas (nombre, area_id) VALUES ('Literatura', 2);
INSERT INTO subareas (nombre, area_id) VALUES ('Plan Lector', 2);
INSERT INTO subareas (nombre, area_id) VALUES ('R.V.', 2);

-- Ciencias
INSERT INTO subareas (nombre, area_id) VALUES ('Física', 3);
INSERT INTO subareas (nombre, area_id) VALUES ('Química', 3);
INSERT INTO subareas (nombre, area_id) VALUES ('Biología', 3);
