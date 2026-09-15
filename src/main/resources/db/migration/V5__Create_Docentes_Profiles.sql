-- ==============================================================================
-- V5: Arquitectura de Perfiles de Profesores (Docentes)
-- ==============================================================================

-- 1. Tabla de Docentes (Perfiles de Profesores)
CREATE TABLE IF NOT EXISTS docentes (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    especialidad VARCHAR(255),
    email VARCHAR(255),
    activo BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Insertar Docente Principal por Defecto (Prof. James Piñas)
INSERT INTO docentes (nombre, especialidad, activo)
SELECT 'Prof. James Piñas', 'Matemática y Ciencias', TRUE
WHERE NOT EXISTS (SELECT 1 FROM docentes WHERE nombre = 'Prof. James Piñas');

-- 3. Vincular horario_detalles con docente_id
ALTER TABLE horario_detalles ADD COLUMN IF NOT EXISTS docente_id BIGINT;

-- Asignar los registros existentes al Docente 1 (Prof. James Piñas)
UPDATE horario_detalles 
SET docente_id = (SELECT id FROM docentes WHERE nombre = 'Prof. James Piñas' LIMIT 1)
WHERE docente_id IS NULL;

-- Agregar clave foránea de forma segura
DO $$ 
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_horario_detalles_docente') THEN
        ALTER TABLE horario_detalles 
        ADD CONSTRAINT fk_horario_detalles_docente 
        FOREIGN KEY (docente_id) REFERENCES docentes(id) ON DELETE CASCADE;
    END IF;
END $$;

-- 4. Vincular propositos con docente_id
ALTER TABLE propositos ADD COLUMN IF NOT EXISTS docente_id BIGINT;

-- Asignar propósitos existentes al Docente 1 (Prof. James Piñas)
UPDATE propositos 
SET docente_id = (SELECT id FROM docentes WHERE nombre = 'Prof. James Piñas' LIMIT 1)
WHERE docente_id IS NULL;

-- Quitar la restricción previa de subarea_id único global
ALTER TABLE propositos DROP CONSTRAINT IF EXISTS propositos_subarea_id_key;

-- Nueva restricción: Un propósito por subárea por cada docente de forma segura
DO $$ 
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'uk_propositos_docente_subarea') THEN
        ALTER TABLE propositos 
        ADD CONSTRAINT uk_propositos_docente_subarea 
        UNIQUE (docente_id, subarea_id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_propositos_docente') THEN
        ALTER TABLE propositos 
        ADD CONSTRAINT fk_propositos_docente 
        FOREIGN KEY (docente_id) REFERENCES docentes(id) ON DELETE CASCADE;
    END IF;
END $$;

-- 5. Tabla para personalización de Temarios por Docente
CREATE TABLE IF NOT EXISTS docente_temas (
    id BIGSERIAL PRIMARY KEY,
    docente_id BIGINT NOT NULL REFERENCES docentes(id) ON DELETE CASCADE,
    subarea_id BIGINT NOT NULL REFERENCES subareas(id) ON DELETE CASCADE,
    grado VARCHAR(50) NOT NULL,
    numero_semana INT NOT NULL,
    tema VARCHAR(500) NOT NULL,
    acotacion VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_docente_tema_semana UNIQUE (docente_id, subarea_id, grado, numero_semana)
);

CREATE INDEX IF NOT EXISTS idx_docente_temas_lookup 
ON docente_temas (docente_id, subarea_id, grado, numero_semana);
