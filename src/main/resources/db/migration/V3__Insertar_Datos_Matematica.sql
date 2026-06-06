-- 1. Insertar el Área Principal (Asumimos que tomará el ID 1 al ser el primero)
INSERT INTO areas (nombre) VALUES ('Matemática');

-- 2. Insertar las Subáreas (Cursos) vinculadas al Área 1
INSERT INTO subareas (nombre, area_id) VALUES ('Aritmética', 1); -- ID 1
INSERT INTO subareas (nombre, area_id) VALUES ('Álgebra', 1);    -- ID 2
INSERT INTO subareas (nombre, area_id) VALUES ('Geometría', 1);  -- ID 3
INSERT INTO subareas (nombre, area_id) VALUES ('Trigonometría', 1); --ID 4
INSERT INTO subareas (nombre, area_id) VALUES ('Razonamiento Matemático', 1); --ID 5

-- 3. Insertar los Temas de la Semana 1 para todos los grados

-- Aritmética (subarea_id = 1)
INSERT INTO temas (numero_semana, grado, descripcion, subarea_id) VALUES 
(1, '1ro Secundaria', 'Introducción a los Números Naturales', 1),
(1, '2do Secundaria', 'Teoría de Conjuntos y Aplicaciones', 1),
(1, '3ro Secundaria', 'Sistemas de Numeración', 1),
(1, '4to Secundaria', 'Lógica Proposicional', 1),
(1, '5to Secundaria', 'Magnitudes Proporcionales y Reparto', 1);

-- Álgebra (subarea_id = 2)
INSERT INTO temas (numero_semana, grado, descripcion, subarea_id) VALUES 
(1, '1ro Secundaria', 'Expresiones Algebraicas Básicas', 2),
(1, '2do Secundaria', 'Leyes de Exponentes', 2),
(1, '3ro Secundaria', 'Polinomios: Grados y Valor Numérico', 2),
(1, '4to Secundaria', 'Productos Notables', 2),
(1, '5to Secundaria', 'Ecuaciones de Primer y Segundo Grado', 2);

-- Geometría (subarea_id = 3)
INSERT INTO temas (numero_semana, grado, descripcion, subarea_id) VALUES 
(1, '1ro Secundaria', 'Segmentos y Ángulos', 3),
(1, '2do Secundaria', 'Triángulos: Propiedades Fundamentales', 3),
(1, '3ro Secundaria', 'Congruencia de Triángulos', 3),
(1, '4to Secundaria', 'Polígonos: Propiedades', 3),
(1, '5to Secundaria', 'Cuadriláteros y Trapecios', 3);

--Trigonometría (subarea_id = 4)
INSERT INTO temas (numero_semana, grado, descripcion, subarea_id) VALUES 
(1, '1ro Secundaria', 'Ángulos Trigonométrico I', 4),
(1, '2do Secundaria', 'Ángulos Trigonométrico II', 4),
(1, '3ro Secundaria', 'Ángulos Trigonométrico III', 4),
(1, '4to Secundaria', 'Ángulos Trigonométrico IV', 4),
(1, '5to Secundaria', 'Ángulos Trigonométrico V', 4);

--Razonamiento Matemático (subarea_id = 5)
INSERT INTO temas (numero_semana, grado, descripcion, subarea_id) VALUES 
(1, '1ro Secundaria', 'Ángulos I', 5),
(1, '2do Secundaria', 'Ángulos II', 5),
(1, '3ro Secundaria', 'Ángulos III', 5),
(1, '4to Secundaria', 'Ángulos IV', 5),
(1, '5to Secundaria', 'Ángulos V', 5);