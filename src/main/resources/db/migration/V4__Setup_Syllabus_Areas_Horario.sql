-- ==============================================================================
-- V4: Configuración de Áreas, Subáreas, Horario Oficial del Docente y Propósitos CNEB
-- ==============================================================================

-- 1. Insertar Área Ciencias si no existe
INSERT INTO areas (nombre) VALUES ('Ciencias') 
ON CONFLICT (nombre) DO NOTHING;

-- 2. Insertar Subáreas de Ciencias
INSERT INTO subareas (nombre, area_id) 
SELECT 'Ciencia y Ambiente', id FROM areas WHERE nombre = 'Ciencias'
ON CONFLICT (nombre, area_id) DO NOTHING;

INSERT INTO subareas (nombre, area_id) 
SELECT 'Química', id FROM areas WHERE nombre = 'Ciencias'
ON CONFLICT (nombre, area_id) DO NOTHING;

INSERT INTO subareas (nombre, area_id) 
SELECT 'Física', id FROM areas WHERE nombre = 'Ciencias'
ON CONFLICT (nombre, area_id) DO NOTHING;

-- 3. Limpiar registros obsoletos / de prueba en horario_detalles
DELETE FROM horario_detalles;

-- 4. Insertar Horario Semanal Oficial del Docente (Prof. James Piñas)
-- Lunes:
-- Periodo 1-2 (2 horas): Ciencia y Ambiente - 5to primaria
-- Periodo 3-4 (2 horas): Álgebra - III nivel
-- Periodo 5-6 (2 horas): Álgebra - II nivel
-- Periodo 7-8 (2 horas): Álgebra - I nivel
INSERT INTO horario_detalles (horario_periodo_id, docente, subarea_id, grado, dia, periodo, horas_pedagogicas)
SELECT 2, 'Prof. James Piñas', id, '5to primaria', 'Lunes', 1, 2 FROM subareas WHERE nombre = 'Ciencia y Ambiente';

INSERT INTO horario_detalles (horario_periodo_id, docente, subarea_id, grado, dia, periodo, horas_pedagogicas)
SELECT 2, 'Prof. James Piñas', id, 'III nivel', 'Lunes', 3, 2 FROM subareas WHERE nombre = 'Álgebra';

INSERT INTO horario_detalles (horario_periodo_id, docente, subarea_id, grado, dia, periodo, horas_pedagogicas)
SELECT 2, 'Prof. James Piñas', id, 'II nivel', 'Lunes', 5, 2 FROM subareas WHERE nombre = 'Álgebra';

INSERT INTO horario_detalles (horario_periodo_id, docente, subarea_id, grado, dia, periodo, horas_pedagogicas)
SELECT 2, 'Prof. James Piñas', id, 'I nivel', 'Lunes', 7, 2 FROM subareas WHERE nombre = 'Álgebra';

-- Martes:
-- Periodo 1-2 (2 horas): Ciencia y Ambiente - 6to primaria
-- Periodo 3-4 (2 horas): Trigonometría - 6to primaria
INSERT INTO horario_detalles (horario_periodo_id, docente, subarea_id, grado, dia, periodo, horas_pedagogicas)
SELECT 2, 'Prof. James Piñas', id, '6to primaria', 'Martes', 1, 2 FROM subareas WHERE nombre = 'Ciencia y Ambiente';

INSERT INTO horario_detalles (horario_periodo_id, docente, subarea_id, grado, dia, periodo, horas_pedagogicas)
SELECT 2, 'Prof. James Piñas', id, '6to primaria', 'Martes', 3, 2 FROM subareas WHERE nombre = 'Trigonometría';

-- Miércoles:
-- Periodo 1-2 (2 horas): Química - II nivel
-- Periodo 3-4 (2 horas): Química - III nivel
-- Periodo 5-6 (2 horas): Aritmética - 6to primaria
-- Periodo 7-8 (2 horas): Trigonometría - 6to primaria
INSERT INTO horario_detalles (horario_periodo_id, docente, subarea_id, grado, dia, periodo, horas_pedagogicas)
SELECT 2, 'Prof. James Piñas', id, 'II nivel', 'Miércoles', 1, 2 FROM subareas WHERE nombre = 'Química';

INSERT INTO horario_detalles (horario_periodo_id, docente, subarea_id, grado, dia, periodo, horas_pedagogicas)
SELECT 2, 'Prof. James Piñas', id, 'III nivel', 'Miércoles', 3, 2 FROM subareas WHERE nombre = 'Química';

INSERT INTO horario_detalles (horario_periodo_id, docente, subarea_id, grado, dia, periodo, horas_pedagogicas)
SELECT 2, 'Prof. James Piñas', id, '6to primaria', 'Miércoles', 5, 2 FROM subareas WHERE nombre = 'Aritmética';

INSERT INTO horario_detalles (horario_periodo_id, docente, subarea_id, grado, dia, periodo, horas_pedagogicas)
SELECT 2, 'Prof. James Piñas', id, '6to primaria', 'Miércoles', 7, 2 FROM subareas WHERE nombre = 'Trigonometría';

-- Viernes:
-- Periodo 1-2 (2 horas): Aritmética - 5to primaria
-- Periodo 3-4 (2 horas): Física - I nivel
-- Periodo 5-6 (2 horas): Física - II nivel
-- Periodo 7-8 (2 horas): Física - III nivel
INSERT INTO horario_detalles (horario_periodo_id, docente, subarea_id, grado, dia, periodo, horas_pedagogicas)
SELECT 2, 'Prof. James Piñas', id, '5to primaria', 'Viernes', 1, 2 FROM subareas WHERE nombre = 'Aritmética';

INSERT INTO horario_detalles (horario_periodo_id, docente, subarea_id, grado, dia, periodo, horas_pedagogicas)
SELECT 2, 'Prof. James Piñas', id, 'I nivel', 'Viernes', 3, 2 FROM subareas WHERE nombre = 'Física';

INSERT INTO horario_detalles (horario_periodo_id, docente, subarea_id, grado, dia, periodo, horas_pedagogicas)
SELECT 2, 'Prof. James Piñas', id, 'II nivel', 'Viernes', 5, 2 FROM subareas WHERE nombre = 'Física';

INSERT INTO horario_detalles (horario_periodo_id, docente, subarea_id, grado, dia, periodo, horas_pedagogicas)
SELECT 2, 'Prof. James Piñas', id, 'III nivel', 'Viernes', 7, 2 FROM subareas WHERE nombre = 'Física';

-- 5. Insertar Propósitos de Aprendizaje (CNEB) para las 6 subáreas
INSERT INTO propositos (competencia, desempeno, enfoque, subarea_id)
SELECT 
    'Resuelve problemas de regularidad, equivalencia y cambio.',
    'Traduce datos y condiciones a expresiones algebraicas y gráficas. Usa estrategias heurísticas para determinar incógnitas y simplificar expresiones y polinomios.',
    'Búsqueda de la excelencia / Orientación al bien común',
    id 
FROM subareas WHERE nombre = 'Álgebra'
ON CONFLICT (subarea_id) DO UPDATE SET 
    competencia = EXCLUDED.competencia,
    desempeno = EXCLUDED.desempeno,
    enfoque = EXCLUDED.enfoque;

INSERT INTO propositos (competencia, desempeno, enfoque, subarea_id)
SELECT 
    'Resuelve problemas de cantidad.',
    'Traduce cantidades a expresiones numéricas. Aplica estrategias y procedimientos de estimación y cálculo con números y operaciones fundamentales.',
    'Búsqueda de la excelencia',
    id 
FROM subareas WHERE nombre = 'Aritmética'
ON CONFLICT (subarea_id) DO UPDATE SET 
    competencia = EXCLUDED.competencia,
    desempeno = EXCLUDED.desempeno,
    enfoque = EXCLUDED.enfoque;

INSERT INTO propositos (competencia, desempeno, enfoque, subarea_id)
SELECT 
    'Resuelve problemas de forma, movimiento y localización.',
    'Modela características geométricas y angulares mediante razones trigonométricas. Emplea estrategias y fórmulas trigonométricas aplicadas al contexto.',
    'Búsqueda de la excelencia',
    id 
FROM subareas WHERE nombre = 'Trigonometría'
ON CONFLICT (subarea_id) DO UPDATE SET 
    competencia = EXCLUDED.competencia,
    desempeno = EXCLUDED.desempeno,
    enfoque = EXCLUDED.enfoque;

INSERT INTO propositos (competencia, desempeno, enfoque, subarea_id)
SELECT 
    'Explica el mundo físico basándose en conocimientos sobre los seres vivos, materia y energía, biodiversidad, Tierra y universo.',
    'Comprende y usa conocimientos sobre los seres vivos, materia y energía. Evalúa las implicancias del quehacer científico y tecnológico en el medio ambiente.',
    'Enfoque ambiental',
    id 
FROM subareas WHERE nombre = 'Ciencia y Ambiente'
ON CONFLICT (subarea_id) DO UPDATE SET 
    competencia = EXCLUDED.competencia,
    desempeno = EXCLUDED.desempeno,
    enfoque = EXCLUDED.enfoque;

INSERT INTO propositos (competencia, desempeno, enfoque, subarea_id)
SELECT 
    'Explica el mundo físico basándose en conocimientos sobre la materia, energía y transformaciones químicas.',
    'Fundamenta la estructura de la materia, enlaces y reacciones químicas. Analiza los cambios y propiedades en procesos experimentales de laboratorio.',
    'Enfoque ambiental / Científico y tecnológico',
    id 
FROM subareas WHERE nombre = 'Química'
ON CONFLICT (subarea_id) DO UPDATE SET 
    competencia = EXCLUDED.competencia,
    desempeno = EXCLUDED.desempeno,
    enfoque = EXCLUDED.enfoque;

INSERT INTO propositos (competencia, desempeno, enfoque, subarea_id)
SELECT 
    'Explica el mundo físico basándose en conocimientos sobre los fenómenos físicos, materia y energía.',
    'Aplica conceptos de cinemática, dinámica y energía para predecir y explicar fenómenos físicos del entorno y resolver problemas prácticos con rigor.',
    'Búsqueda de la excelencia / Científico y tecnológico',
    id 
FROM subareas WHERE nombre = 'Física'
ON CONFLICT (subarea_id) DO UPDATE SET 
    competencia = EXCLUDED.competencia,
    desempeno = EXCLUDED.desempeno,
    enfoque = EXCLUDED.enfoque;
