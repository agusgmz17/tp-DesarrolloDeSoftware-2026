-- Datos de prueba de Capit@l Humano.
-- Equivalen a lo que carga DataLoader.java al iniciar el backend sobre una base vacía.
-- Requiere el esquema de esquema.sql. Las fechas son relativas al momento de ejecución (NOW()),
-- así los cuestionarios ACTIVOS / EN_PROCESO conservan la antigüedad que se quiere probar.

BEGIN;

-- Usuario consultor (login mock: CONSULTOR / 1234)
INSERT INTO usuario (nombre_usuario) VALUES ('CONSULTOR') ON CONFLICT DO NOTHING;

-- Empresas
INSERT INTO empresa (id, razon_social, cuit) VALUES (1, 'TechSolutions S.A.', '30-71234567-8');
INSERT INTO empresa (id, razon_social, cuit) VALUES (2, 'DataTechArgentina', '30-71987654-3');
INSERT INTO empresa (id, razon_social, cuit) VALUES (3, 'Innova Tech Group', '30-70555444-1');
INSERT INTO empresa (id, razon_social, cuit) VALUES (4, 'Softtek', '30-70998877-2');
INSERT INTO empresa (id, razon_social, cuit) VALUES (5, 'GlobalCloud Labs', '30-71665544-9');

-- Competencias
INSERT INTO competencia (id, codigo, nombre, descripcion, tipo, eliminado) VALUES (1, 'COMP01', 'Gestión de Proyectos', 'Planificación y control de proyectos', 'TECNICA', FALSE);
INSERT INTO competencia (id, codigo, nombre, descripcion, tipo, eliminado) VALUES (2, 'COMP02', 'Trabajo en Equipo', 'Colaboración efectiva en grupos multidisciplinarios', 'ACTITUDINAL', FALSE);
INSERT INTO competencia (id, codigo, nombre, descripcion, tipo, eliminado) VALUES (3, 'COMP03', 'Liderazgo', 'Capacidad de guiar y motivar equipos', 'ACTITUDINAL', FALSE);
INSERT INTO competencia (id, codigo, nombre, descripcion, tipo, eliminado) VALUES (4, 'COMP04', 'Calidad y Testing', 'Aseguramiento de calidad y pruebas de software', 'TECNICA', FALSE);
INSERT INTO competencia (id, codigo, nombre, descripcion, tipo, eliminado) VALUES (5, 'COMP05', 'Arquitectura Cloud', 'Diseño de soluciones distribuidas en la nube', 'TECNICA', FALSE);

-- Factores
INSERT INTO factor (id, codigo, nombre, descripcion, nro_orden, id_competencia, eliminado) VALUES (1, 'FAC01', 'Gestión del tiempo', 'Estimación y control de cronogramas', 1, 1, FALSE);
INSERT INTO factor (id, codigo, nombre, descripcion, nro_orden, id_competencia, eliminado) VALUES (2, 'FAC02', 'Gestión del alcance', 'Definición de requerimientos y entregables', 2, 1, FALSE);
INSERT INTO factor (id, codigo, nombre, descripcion, nro_orden, id_competencia, eliminado) VALUES (3, 'FAC03', 'Comunicación', 'Claridad al transmitir ideas en equipo', 1, 2, FALSE);
INSERT INTO factor (id, codigo, nombre, descripcion, nro_orden, id_competencia, eliminado) VALUES (4, 'FAC04', 'Colaboración', 'Apoyo mutuo e integración en el equipo', 2, 2, FALSE);
INSERT INTO factor (id, codigo, nombre, descripcion, nro_orden, id_competencia, eliminado) VALUES (5, 'FAC05', 'Toma de decisiones', 'Resolución de conflictos bajo presión', 1, 3, FALSE);
INSERT INTO factor (id, codigo, nombre, descripcion, nro_orden, id_competencia, eliminado) VALUES (6, 'FAC06', 'Pruebas y Automatización', 'Diseño de casos de prueba y detección de defectos', 1, 4, FALSE);

-- Preguntas
INSERT INTO pregunta (id, nombre, enunciado, descripcion, id_factor, eliminado) VALUES (1, 'Actividad Fin-Comienzo', '¿Qué implica una dependencia Fin-Comienzo en un cronograma?', 'Pregunta de evaluación sobre Gestión del tiempo', 1, FALSE);
INSERT INTO pregunta (id, nombre, enunciado, descripcion, id_factor, eliminado) VALUES (2, 'Cálculo Valor Ganado', '¿Cómo se interpreta un índice de desempeño del cronograma (SPI) menor a 1?', 'Pregunta de evaluación sobre Gestión del tiempo', 1, FALSE);
INSERT INTO pregunta (id, nombre, enunciado, descripcion, id_factor, eliminado) VALUES (3, 'Camino Crítico', '¿Qué caracteriza a las tareas que forman parte del camino crítico?', 'Pregunta de evaluación sobre Gestión del tiempo', 1, FALSE);
INSERT INTO pregunta (id, nombre, enunciado, descripcion, id_factor, eliminado) VALUES (4, 'Línea Base Requerimientos', '¿Cuándo corresponde actualizar la línea base del alcance?', 'Pregunta de evaluación sobre Gestión del alcance', 2, FALSE);
INSERT INTO pregunta (id, nombre, enunciado, descripcion, id_factor, eliminado) VALUES (5, 'Control de Cambios', '¿Qué paso es obligatorio ante una solicitud de cambio de alcance?', 'Pregunta de evaluación sobre Gestión del alcance', 2, FALSE);
INSERT INTO pregunta (id, nombre, enunciado, descripcion, id_factor, eliminado) VALUES (6, 'Estructura EDT', '¿Cuál es el objetivo principal de la Estructura de Desglose del Trabajo (EDT)?', 'Pregunta de evaluación sobre Gestión del alcance', 2, FALSE);
INSERT INTO pregunta (id, nombre, enunciado, descripcion, id_factor, eliminado) VALUES (7, 'Feedback en Equipo', '¿Cómo reaccionás cuando un compañero señala un error en tu código?', 'Pregunta de evaluación sobre Comunicación', 3, FALSE);
INSERT INTO pregunta (id, nombre, enunciado, descripcion, id_factor, eliminado) VALUES (8, 'Escucha Activa', 'Ante un desacuerdo técnico en una reunión de equipo, ¿qué hacés primero?', 'Pregunta de evaluación sobre Comunicación', 3, FALSE);
INSERT INTO pregunta (id, nombre, enunciado, descripcion, id_factor, eliminado) VALUES (9, 'Comunicación de Bloqueos', 'Si llevás medio día trabado con un error crítico, ¿qué hacés?', 'Pregunta de evaluación sobre Comunicación', 3, FALSE);
INSERT INTO pregunta (id, nombre, enunciado, descripcion, id_factor, eliminado) VALUES (10, 'Apoyo a Compañeros', 'Terminaste tus tareas del sprint antes de tiempo y un par está atrasado. ¿Qué hacés?', 'Pregunta de evaluación sobre Colaboración', 4, FALSE);
INSERT INTO pregunta (id, nombre, enunciado, descripcion, id_factor, eliminado) VALUES (11, 'Documentación Compartida', '¿Por qué es clave documentar decisiones técnicas en un proyecto grupal?', 'Pregunta de evaluación sobre Colaboración', 4, FALSE);
INSERT INTO pregunta (id, nombre, enunciado, descripcion, id_factor, eliminado) VALUES (12, 'Priorización Crítica', 'Si dos entregables vencen hoy y solo podés terminar uno, ¿cómo decidís?', 'Pregunta de evaluación sobre Toma de decisiones', 5, FALSE);
INSERT INTO pregunta (id, nombre, enunciado, descripcion, id_factor, eliminado) VALUES (13, 'Delegación', '¿Qué criterio usás para delegar una tarea urgente?', 'Pregunta de evaluación sobre Toma de decisiones', 5, FALSE);
INSERT INTO pregunta (id, nombre, enunciado, descripcion, id_factor, eliminado) VALUES (14, 'Gestión de Conflictos', 'Dos miembros de tu equipo discuten por la arquitectura a usar. ¿Cómo intervenís?', 'Pregunta de evaluación sobre Toma de decisiones', 5, FALSE);
INSERT INTO pregunta (id, nombre, enunciado, descripcion, id_factor, eliminado) VALUES (15, 'Pruebas de Regresión', '¿Cuál es el propósito principal de una prueba de regresión?', 'Pregunta de evaluación sobre Pruebas y Automatización', 6, FALSE);
INSERT INTO pregunta (id, nombre, enunciado, descripcion, id_factor, eliminado) VALUES (16, 'Reporte de Defectos', '¿Qué información es indispensable al reportar un bug?', 'Pregunta de evaluación sobre Pruebas y Automatización', 6, FALSE);
INSERT INTO pregunta (id, nombre, enunciado, descripcion, id_factor, eliminado) VALUES (17, 'Pregunta Obsoleta QA', '¿Esta pregunta eliminada debería aparecer en las búsquedas?', 'Pregunta de evaluación sobre Pruebas y Automatización', 6, TRUE);

-- Opciones de respuesta
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (1, 'La tarea sucesora solo inicia cuando finaliza la predecesora', 'La tarea sucesora solo inicia cuando finaliza la predecesora', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (2, 'Ambas tareas deben finalizar exactamente en la misma fecha', 'Ambas tareas deben finalizar exactamente en la misma fecha', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (3, 'La sucesora puede iniciar antes de terminar la predecesora', 'La sucesora puede iniciar antes de terminar la predecesora', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (4, 'El proyecto está adelantado respecto al plan original', 'El proyecto está adelantado respecto al plan original', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (5, 'El proyecto presenta retraso respecto al cronograma planificado', 'El proyecto presenta retraso respecto al cronograma planificado', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (6, 'El proyecto está en fecha pero con sobrecosto presupuestario', 'El proyecto está en fecha pero con sobrecosto presupuestario', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (7, 'Tienen holgura cero y cualquier atraso demora el proyecto', 'Tienen holgura cero y cualquier atraso demora el proyecto', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (8, 'Pueden postergarse sin afectar la fecha final de entrega', 'Pueden postergarse sin afectar la fecha final de entrega', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (9, 'Son únicamente las tareas asignadas al líder del equipo', 'Son únicamente las tareas asignadas al líder del equipo', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (10, 'Solo cuando un cambio es aprobado por el control de cambios', 'Solo cuando un cambio es aprobado por el control de cambios', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (11, 'Cada vez que un desarrollador detecta una mejora técnica', 'Cada vez que un desarrollador detecta una mejora técnica', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (12, 'Cuando el cliente lo pide por correo sin validación formal', 'Cuando el cliente lo pide por correo sin validación formal', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (13, 'Implementar el cambio de inmediato para no frenar al equipo', 'Implementar el cambio de inmediato para no frenar al equipo', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (14, 'Avisar verbalmente al equipo durante la reunión diaria', 'Avisar verbalmente al equipo durante la reunión diaria', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (15, 'Evaluar impacto en tiempo, costo y calidad antes de aprobar', 'Evaluar impacto en tiempo, costo y calidad antes de aprobar', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (16, 'Listar únicamente los gastos de infraestructura del proyecto', 'Listar únicamente los gastos de infraestructura del proyecto', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (17, 'Dividir los entregables en paquetes de trabajo manejables', 'Dividir los entregables en paquetes de trabajo manejables', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (18, 'Registrar las asistencias diarias de los integrantes', 'Registrar las asistencias diarias de los integrantes', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (19, 'Analizo la observación, agradezco el aporte y corrijo el error', 'Analizo la observación, agradezco el aporte y corrijo el error', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (20, 'Lo corrijo en silencio y evito pedir revisiones a futuro', 'Lo corrijo en silencio y evito pedir revisiones a futuro', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (21, 'Defiendo mi solución sin revisar si el error existe', 'Defiendo mi solución sin revisar si el error existe', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (22, 'Impongo mi postura basada en mi experiencia previa', 'Impongo mi postura basada en mi experiencia previa', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (23, 'Escucho los argumentos de la otra parte para evaluar opciones', 'Escucho los argumentos de la otra parte para evaluar opciones', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (24, 'Dejo que decida otro integrante para evitar la discusión', 'Dejo que decida otro integrante para evitar la discusión', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (25, 'Espero a la entrega final para no molestar al resto', 'Espero a la entrega final para no molestar al resto', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (26, 'Pido ayuda con contexto claro y pruebas ya realizadas', 'Pido ayuda con contexto claro y pruebas ya realizadas', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (27, 'Menciono que está todo bien hasta resolverlo por mi cuenta', 'Menciono que está todo bien hasta resolverlo por mi cuenta', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (28, 'Ofrezco ayuda para destrabar tareas y cumplir el objetivo grupal', 'Ofrezco ayuda para destrabar tareas y cumplir el objetivo grupal', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (29, 'Espero al próximo sprint porque mi parte ya está cumplida', 'Espero al próximo sprint porque mi parte ya está cumplida', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (30, 'Aviso al líder pero no me involucro con la tarea ajena', 'Aviso al líder pero no me involucro con la tarea ajena', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (31, 'Solo sirve para cumplir con auditorías administrativas', 'Solo sirve para cumplir con auditorías administrativas', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (32, 'Facilita el mantenimiento y la incorporación de nuevos miembros', 'Facilita el mantenimiento y la incorporación de nuevos miembros', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (33, 'Reemplaza por completo la necesidad de conversar en equipo', 'Reemplaza por completo la necesidad de conversar en equipo', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (34, 'Priorizo el de mayor impacto y comunico el desvío del otro', 'Priorizo el de mayor impacto y comunico el desvío del otro', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (35, 'Avanzo un poco en ambos aunque ninguno quede terminado', 'Avanzo un poco en ambos aunque ninguno quede terminado', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (36, 'Elijo el más rápido de resolver sin consultar prioridades', 'Elijo el más rápido de resolver sin consultar prioridades', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (37, 'Asignarla a la primera persona libre sin dar contexto', 'Asignarla a la primera persona libre sin dar contexto', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (38, 'Elegir a quien tenga las habilidades y dar objetivos claros', 'Elegir a quien tenga las habilidades y dar objetivos claros', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (39, 'Hacerla yo mismo para evitar explicar los detalles', 'Hacerla yo mismo para evitar explicar los detalles', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (40, 'Facilito un análisis objetivo basado en requisitos y riesgos', 'Facilito un análisis objetivo basado en requisitos y riesgos', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (41, 'Ignoro el conflicto para que lo resuelvan solos', 'Ignoro el conflicto para que lo resuelvan solos', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (42, 'Elijo al azar una propuesta para cerrar el tema rápido', 'Elijo al azar una propuesta para cerrar el tema rápido', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (43, 'Verificar que cambios recientes no rompieron funciones previas', 'Verificar que cambios recientes no rompieron funciones previas', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (44, 'Medir únicamente la velocidad de carga del servidor', 'Medir únicamente la velocidad de carga del servidor', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (45, 'Validar solo el diseño visual de la pantalla de inicio', 'Validar solo el diseño visual de la pantalla de inicio', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (46, 'Solo el título del error sin capturas ni contexto', 'Solo el título del error sin capturas ni contexto', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (47, 'Pasos para reproducirlo, resultado esperado y resultado actual', 'Pasos para reproducirlo, resultado esperado y resultado actual', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (48, 'Únicamente el nombre del programador que tocó el módulo', 'Únicamente el nombre del programador que tocó el módulo', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (49, 'No debe mostrarse por estar eliminada lógicamente', 'No debe mostrarse por estar eliminada lógicamente', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (50, 'Debe mostrarse siempre en resultados', 'Debe mostrarse siempre en resultados', FALSE);
INSERT INTO opcion_de_respuesta (id, nombre, descripcion, eliminado) VALUES (51, 'Solo debe mostrarse en algunos casos', 'Solo debe mostrarse en algunos casos', FALSE);

-- Items de respuesta (opción + orden + ponderación de cada pregunta)
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (1, 1, 10.0, 1, 1);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (2, 2, 0.0, 1, 2);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (3, 3, 5.0, 1, 3);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (4, 1, 0.0, 2, 4);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (5, 2, 10.0, 2, 5);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (6, 3, 5.0, 2, 6);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (7, 1, 10.0, 3, 7);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (8, 2, 0.0, 3, 8);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (9, 3, 5.0, 3, 9);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (10, 1, 10.0, 4, 10);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (11, 2, 0.0, 4, 11);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (12, 3, 5.0, 4, 12);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (13, 1, 0.0, 5, 13);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (14, 2, 5.0, 5, 14);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (15, 3, 10.0, 5, 15);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (16, 1, 0.0, 6, 16);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (17, 2, 10.0, 6, 17);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (18, 3, 5.0, 6, 18);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (19, 1, 10.0, 7, 19);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (20, 2, 5.0, 7, 20);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (21, 3, 0.0, 7, 21);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (22, 1, 0.0, 8, 22);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (23, 2, 10.0, 8, 23);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (24, 3, 5.0, 8, 24);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (25, 1, 0.0, 9, 25);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (26, 2, 10.0, 9, 26);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (27, 3, 5.0, 9, 27);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (28, 1, 10.0, 10, 28);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (29, 2, 0.0, 10, 29);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (30, 3, 5.0, 10, 30);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (31, 1, 0.0, 11, 31);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (32, 2, 10.0, 11, 32);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (33, 3, 5.0, 11, 33);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (34, 1, 10.0, 12, 34);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (35, 2, 0.0, 12, 35);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (36, 3, 5.0, 12, 36);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (37, 1, 0.0, 13, 37);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (38, 2, 10.0, 13, 38);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (39, 3, 5.0, 13, 39);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (40, 1, 10.0, 14, 40);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (41, 2, 0.0, 14, 41);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (42, 3, 5.0, 14, 42);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (43, 1, 10.0, 15, 43);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (44, 2, 0.0, 15, 44);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (45, 3, 5.0, 15, 45);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (46, 1, 0.0, 16, 46);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (47, 2, 10.0, 16, 47);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (48, 3, 5.0, 16, 48);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (49, 1, 10.0, 17, 49);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (50, 2, 0.0, 17, 50);
INSERT INTO items_respuesta (id, orden, ponderacion, id_pregunta, id_opcion_respuesta) VALUES (51, 3, 5.0, 17, 51);

-- Puestos
INSERT INTO puesto (id, codigo, nombre_puesto, descripcion, id_empresa, eliminado) VALUES (1, 'C001', 'Analista Programador Senior', 'Desarrollo backend Java y gestión técnica', 1, FALSE);
INSERT INTO puesto (id, codigo, nombre_puesto, descripcion, id_empresa, eliminado) VALUES (2, 'C002', 'Especialista en Testing QA', 'Automatización y pruebas funcionales', 2, FALSE);
INSERT INTO puesto (id, codigo, nombre_puesto, descripcion, id_empresa, eliminado) VALUES (3, 'C003', 'Desarrollador Jr', 'Desarrollo de funcionalidades y soporte de testing', 4, FALSE);
INSERT INTO puesto (id, codigo, nombre_puesto, descripcion, id_empresa, eliminado) VALUES (4, 'C004', 'Arquitecto Cloud', 'Diseño de infraestructura y migración cloud', 5, FALSE);
INSERT INTO puesto (id, codigo, nombre_puesto, descripcion, id_empresa, eliminado) VALUES (5, 'C005', 'Líder de Proyecto (PM)', 'Dirección de equipos de software', 3, FALSE);

-- Competencias requeridas por puesto
INSERT INTO puesto_competencia (id, id_puesto, id_competencia, ponderacion_requerida) VALUES (1, 1, 1, 8.0);
INSERT INTO puesto_competencia (id, id_puesto, id_competencia, ponderacion_requerida) VALUES (2, 1, 2, 7.0);
INSERT INTO puesto_competencia (id, id_puesto, id_competencia, ponderacion_requerida) VALUES (3, 1, 3, 6.0);
INSERT INTO puesto_competencia (id, id_puesto, id_competencia, ponderacion_requerida) VALUES (4, 2, 1, 6.0);
INSERT INTO puesto_competencia (id, id_puesto, id_competencia, ponderacion_requerida) VALUES (5, 2, 2, 7.0);
INSERT INTO puesto_competencia (id, id_puesto, id_competencia, ponderacion_requerida) VALUES (6, 2, 4, 7.5);
INSERT INTO puesto_competencia (id, id_puesto, id_competencia, ponderacion_requerida) VALUES (7, 3, 2, 6.0);
INSERT INTO puesto_competencia (id, id_puesto, id_competencia, ponderacion_requerida) VALUES (8, 3, 4, 6.0);
INSERT INTO puesto_competencia (id, id_puesto, id_competencia, ponderacion_requerida) VALUES (9, 4, 1, 7.0);
INSERT INTO puesto_competencia (id, id_puesto, id_competencia, ponderacion_requerida) VALUES (10, 4, 5, 8.0);
INSERT INTO puesto_competencia (id, id_puesto, id_competencia, ponderacion_requerida) VALUES (11, 5, 1, 8.0);
INSERT INTO puesto_competencia (id, id_puesto, id_competencia, ponderacion_requerida) VALUES (12, 5, 3, 8.0);

-- Candidatos
INSERT INTO candidato (nro_candidato, apellido, nombre, tipo_documento, nro_documento, fecha_nacimiento, genero, nacionalidad, email, escolaridad, eliminado) VALUES ('001', 'Lopez', 'Hector', 'DNI', '40321569', CURRENT_DATE, 'No especificado', 'Argentina', 'hector.lopez@mail.com', 'Universitario', FALSE);
INSERT INTO candidato (nro_candidato, apellido, nombre, tipo_documento, nro_documento, fecha_nacimiento, genero, nacionalidad, email, escolaridad, eliminado) VALUES ('002', 'Lopez', 'Denis', 'DNI', '38456123', CURRENT_DATE, 'No especificado', 'Argentina', 'denis.lopez@mail.com', 'Universitario', FALSE);
INSERT INTO candidato (nro_candidato, apellido, nombre, tipo_documento, nro_documento, fecha_nacimiento, genero, nacionalidad, email, escolaridad, eliminado) VALUES ('003', 'Garcia', 'Maria', 'DNI', '30592401', CURRENT_DATE, 'No especificado', 'Argentina', 'maria.garcia@mail.com', 'Universitario', FALSE);
INSERT INTO candidato (nro_candidato, apellido, nombre, tipo_documento, nro_documento, fecha_nacimiento, genero, nacionalidad, email, escolaridad, eliminado) VALUES ('004', 'Perez', 'Juana', 'DNI', '34124521', CURRENT_DATE, 'No especificado', 'Argentina', 'juana.perez@mail.com', 'Universitario', FALSE);
INSERT INTO candidato (nro_candidato, apellido, nombre, tipo_documento, nro_documento, fecha_nacimiento, genero, nacionalidad, email, escolaridad, eliminado) VALUES ('005', 'Lopez', 'Marcos', 'DNI', '18444555', CURRENT_DATE, 'No especificado', 'Argentina', 'marcos.lopez@mail.com', 'Universitario', FALSE);
INSERT INTO candidato (nro_candidato, apellido, nombre, tipo_documento, nro_documento, fecha_nacimiento, genero, nacionalidad, email, escolaridad, eliminado) VALUES ('006', 'Fernandez', 'Lucas', 'DNI', '39112233', CURRENT_DATE, 'No especificado', 'Argentina', 'lucas.fernandez@mail.com', 'Universitario', FALSE);
INSERT INTO candidato (nro_candidato, apellido, nombre, tipo_documento, nro_documento, fecha_nacimiento, genero, nacionalidad, email, escolaridad, eliminado) VALUES ('007', 'Martinez', 'Sofia', 'DNI', '41887766', CURRENT_DATE, 'No especificado', 'Argentina', 'sofia.martinez@mail.com', 'Universitario', FALSE);
INSERT INTO candidato (nro_candidato, apellido, nombre, tipo_documento, nro_documento, fecha_nacimiento, genero, nacionalidad, email, escolaridad, eliminado) VALUES ('008', 'Gomez', 'Alfredo', 'DNI', '27345671', CURRENT_DATE, 'No especificado', 'Argentina', 'alfredo.gomez@mail.com', 'Universitario', FALSE);
INSERT INTO candidato (nro_candidato, apellido, nombre, tipo_documento, nro_documento, fecha_nacimiento, genero, nacionalidad, email, escolaridad, eliminado) VALUES ('009', 'Ruiz', 'Valentina', 'DNI', '42556677', CURRENT_DATE, 'No especificado', 'Argentina', 'valentina.ruiz@mail.com', 'Universitario', FALSE);
INSERT INTO candidato (nro_candidato, apellido, nombre, tipo_documento, nro_documento, fecha_nacimiento, genero, nacionalidad, email, escolaridad, eliminado) VALUES ('010', 'Diaz', 'Mateo', 'LE', '15223344', CURRENT_DATE, 'No especificado', 'Argentina', 'mateo.diaz@mail.com', 'Universitario', FALSE);
INSERT INTO candidato (nro_candidato, apellido, nombre, tipo_documento, nro_documento, fecha_nacimiento, genero, nacionalidad, email, escolaridad, eliminado) VALUES ('011', 'Torres', 'Camila', 'LC', '22998877', CURRENT_DATE, 'No especificado', 'Argentina', 'camila.torres@mail.com', 'Universitario', FALSE);
INSERT INTO candidato (nro_candidato, apellido, nombre, tipo_documento, nro_documento, fecha_nacimiento, genero, nacionalidad, email, escolaridad, eliminado) VALUES ('012', 'Romero', 'Julian', 'PP', '90112233', CURRENT_DATE, 'No especificado', 'Argentina', 'julian.romero@mail.com', 'Universitario', FALSE);
INSERT INTO candidato (nro_candidato, apellido, nombre, tipo_documento, nro_documento, fecha_nacimiento, genero, nacionalidad, email, escolaridad, eliminado) VALUES ('013', 'Silva', 'Martina', 'DNI', '43110022', CURRENT_DATE, 'No especificado', 'Argentina', 'martina.silva@mail.com', 'Universitario', FALSE);
INSERT INTO candidato (nro_candidato, apellido, nombre, tipo_documento, nro_documento, fecha_nacimiento, genero, nacionalidad, email, escolaridad, eliminado) VALUES ('014', 'Castro', 'Tomas', 'DNI', '44221133', CURRENT_DATE, 'No especificado', 'Argentina', 'tomas.castro@mail.com', 'Universitario', FALSE);
INSERT INTO candidato (nro_candidato, apellido, nombre, tipo_documento, nro_documento, fecha_nacimiento, genero, nacionalidad, email, escolaridad, eliminado) VALUES ('015', 'Mendez', 'Pedro', 'DNI', '35999888', CURRENT_DATE, 'No especificado', 'Argentina', 'pedro.mendez@mail.com', 'Universitario', FALSE);

-- Evaluaciones
INSERT INTO evaluacion (id, id_puesto, fecha_creacion, nombre_archivo_excel) VALUES (1, 1, NOW() - INTERVAL '72 hours', '2026-11-24-10-00-Analista_Programador_Senior.xls');
INSERT INTO evaluacion (id, id_puesto, fecha_creacion, nombre_archivo_excel) VALUES (2, 1, NOW() - INTERVAL '24 hours', '2026-11-26-09-30-Analista_Programador_Senior.xls');
INSERT INTO evaluacion (id, id_puesto, fecha_creacion, nombre_archivo_excel) VALUES (3, 2, NOW() - INTERVAL '48 hours', '2026-11-25-15-00-Especialista_en_Testing_QA.xls');
INSERT INTO evaluacion (id, id_puesto, fecha_creacion, nombre_archivo_excel) VALUES (4, 3, NOW() - INTERVAL '5 hours', '2026-11-27-08-00-Desarrollador_Jr.xls');

-- Cuestionarios (uno por candidato; los estados cubren todos los casos de uso)
INSERT INTO cuestionario (id, id_evaluacion, nro_candidato, clave_ingreso, estado, puntaje_obtenido, cantidad_accesos, fecha_creacion, fecha_inicio, fecha_fin, fecha_cambio_estado) VALUES (1, 1, '001', 'RdigVeR1', 'COMPLETO', 9.0, 1, NOW() - INTERVAL '72 hours', NOW() - INTERVAL '70 hours', NOW() - INTERVAL '69 hours', NOW() - INTERVAL '69 hours');
INSERT INTO cuestionario (id, id_evaluacion, nro_candidato, clave_ingreso, estado, puntaje_obtenido, cantidad_accesos, fecha_creacion, fecha_inicio, fecha_fin, fecha_cambio_estado) VALUES (2, 1, '006', 'FerLuc88', 'COMPLETO', 8.3, 2, NOW() - INTERVAL '72 hours', NOW() - INTERVAL '65 hours', NOW() - INTERVAL '63 hours', NOW() - INTERVAL '63 hours');
INSERT INTO cuestionario (id, id_evaluacion, nro_candidato, clave_ingreso, estado, puntaje_obtenido, cantidad_accesos, fecha_creacion, fecha_inicio, fecha_fin, fecha_cambio_estado) VALUES (3, 1, '003', 'AbCd1234', 'COMPLETO', 7.2, 2, NOW() - INTERVAL '72 hours', NOW() - INTERVAL '60 hours', NOW() - INTERVAL '58 hours', NOW() - INTERVAL '58 hours');
INSERT INTO cuestionario (id, id_evaluacion, nro_candidato, clave_ingreso, estado, puntaje_obtenido, cantidad_accesos, fecha_creacion, fecha_inicio, fecha_fin, fecha_cambio_estado) VALUES (4, 1, '008', 'IncGom99', 'INCOMPLETO', NULL, 5, NOW() - INTERVAL '72 hours', NOW() - INTERVAL '50 hours', NULL, NOW() - INTERVAL '50 hours');
INSERT INTO cuestionario (id, id_evaluacion, nro_candidato, clave_ingreso, estado, puntaje_obtenido, cantidad_accesos, fecha_creacion, fecha_inicio, fecha_fin, fecha_cambio_estado) VALUES (5, 1, '004', 'XyZ98765', 'EN_PROCESO', NULL, 2, NOW() - INTERVAL '10 hours', NOW() - INTERVAL '4 hours', NULL, NOW() - INTERVAL '4 hours');
INSERT INTO cuestionario (id, id_evaluacion, nro_candidato, clave_ingreso, estado, puntaje_obtenido, cantidad_accesos, fecha_creacion, fecha_inicio, fecha_fin, fecha_cambio_estado) VALUES (6, 1, '005', 'kVjawIss', 'ACTIVO', NULL, 0, NOW(), NULL, NULL, NOW());
INSERT INTO cuestionario (id, id_evaluacion, nro_candidato, clave_ingreso, estado, puntaje_obtenido, cantidad_accesos, fecha_creacion, fecha_inicio, fecha_fin, fecha_cambio_estado) VALUES (7, 1, '002', 'MnOp4567', 'SIN_CONTESTAR', NULL, 0, NOW() - INTERVAL '200 hours', NULL, NULL, NOW() - INTERVAL '200 hours');
INSERT INTO cuestionario (id, id_evaluacion, nro_candidato, clave_ingreso, estado, puntaje_obtenido, cantidad_accesos, fecha_creacion, fecha_inicio, fecha_fin, fecha_cambio_estado) VALUES (8, 2, '007', 'SofMar77', 'COMPLETO', 9.6, 1, NOW() - INTERVAL '24 hours', NOW() - INTERVAL '20 hours', NOW() - INTERVAL '19 hours', NOW() - INTERVAL '19 hours');
INSERT INTO cuestionario (id, id_evaluacion, nro_candidato, clave_ingreso, estado, puntaje_obtenido, cantidad_accesos, fecha_creacion, fecha_inicio, fecha_fin, fecha_cambio_estado) VALUES (9, 2, '009', 'ValRui44', 'COMPLETO', 6.5, 1, NOW() - INTERVAL '24 hours', NOW() - INTERVAL '18 hours', NOW() - INTERVAL '17 hours', NOW() - INTERVAL '17 hours');
INSERT INTO cuestionario (id, id_evaluacion, nro_candidato, clave_ingreso, estado, puntaje_obtenido, cantidad_accesos, fecha_creacion, fecha_inicio, fecha_fin, fecha_cambio_estado) VALUES (10, 2, '010', 'Test2026', 'ACTIVO', NULL, 0, NOW(), NULL, NULL, NOW());
INSERT INTO cuestionario (id, id_evaluacion, nro_candidato, clave_ingreso, estado, puntaje_obtenido, cantidad_accesos, fecha_creacion, fecha_inicio, fecha_fin, fecha_cambio_estado) VALUES (11, 3, '011', 'CamTor11', 'COMPLETO', 8.8, 1, NOW() - INTERVAL '48 hours', NOW() - INTERVAL '45 hours', NOW() - INTERVAL '44 hours', NOW() - INTERVAL '44 hours');
INSERT INTO cuestionario (id, id_evaluacion, nro_candidato, clave_ingreso, estado, puntaje_obtenido, cantidad_accesos, fecha_creacion, fecha_inicio, fecha_fin, fecha_cambio_estado) VALUES (12, 3, '001', 'HecQa001', 'COMPLETO', 6.8, 1, NOW() - INTERVAL '48 hours', NOW() - INTERVAL '40 hours', NOW() - INTERVAL '39 hours', NOW() - INTERVAL '39 hours');
INSERT INTO cuestionario (id, id_evaluacion, nro_candidato, clave_ingreso, estado, puntaje_obtenido, cantidad_accesos, fecha_creacion, fecha_inicio, fecha_fin, fecha_cambio_estado) VALUES (13, 3, '015', 'Venc1234', 'ACTIVO', NULL, 0, NOW() - INTERVAL '360 hours', NULL, NULL, NOW() - INTERVAL '360 hours');
INSERT INTO cuestionario (id, id_evaluacion, nro_candidato, clave_ingreso, estado, puntaje_obtenido, cantidad_accesos, fecha_creacion, fecha_inicio, fecha_fin, fecha_cambio_estado) VALUES (14, 4, '012', 'QaJr2026', 'ACTIVO', NULL, 0, NOW(), NULL, NULL, NOW());
INSERT INTO cuestionario (id, id_evaluacion, nro_candidato, clave_ingreso, estado, puntaje_obtenido, cantidad_accesos, fecha_creacion, fecha_inicio, fecha_fin, fecha_cambio_estado) VALUES (15, 4, '008', 'SinC9988', 'SIN_CONTESTAR', NULL, 0, NOW() - INTERVAL '120 hours', NULL, NULL, NOW() - INTERVAL '120 hours');
-- Cuestionario 5 (EN_PROCESO, candidato 004): bloque 1 contestado, bloque 2 pendiente (sirve para probar "retomar").
INSERT INTO respuesta_cuestionario (id, numero_bloque, fecha_respuesta, id_cuestionario, id_pregunta, id_item_respuesta) VALUES (1, 1, NOW() - INTERVAL '3 hours', 5, 1, 1);
INSERT INTO respuesta_cuestionario (id, numero_bloque, fecha_respuesta, id_cuestionario, id_pregunta, id_item_respuesta) VALUES (2, 1, NOW() - INTERVAL '3 hours', 5, 2, 4);
INSERT INTO respuesta_cuestionario (id, numero_bloque, fecha_respuesta, id_cuestionario, id_pregunta, id_item_respuesta) VALUES (3, 2, NULL, 5, 7, NULL);
INSERT INTO respuesta_cuestionario (id, numero_bloque, fecha_respuesta, id_cuestionario, id_pregunta, id_item_respuesta) VALUES (4, 2, NULL, 5, 8, NULL);

-- Resultados por competencia de los cuestionarios completos
INSERT INTO resultado_competencia (id, id_cuestionario, id_competencia, puntaje_obtenido) VALUES (1, 1, 1, 9.5);
INSERT INTO resultado_competencia (id, id_cuestionario, id_competencia, puntaje_obtenido) VALUES (2, 1, 2, 8.5);
INSERT INTO resultado_competencia (id, id_cuestionario, id_competencia, puntaje_obtenido) VALUES (3, 1, 3, 9.0);
INSERT INTO resultado_competencia (id, id_cuestionario, id_competencia, puntaje_obtenido) VALUES (4, 2, 1, 8.0);
INSERT INTO resultado_competencia (id, id_cuestionario, id_competencia, puntaje_obtenido) VALUES (5, 2, 2, 8.5);
INSERT INTO resultado_competencia (id, id_cuestionario, id_competencia, puntaje_obtenido) VALUES (6, 2, 3, 8.4);
INSERT INTO resultado_competencia (id, id_cuestionario, id_competencia, puntaje_obtenido) VALUES (7, 3, 1, 6.0);
INSERT INTO resultado_competencia (id, id_cuestionario, id_competencia, puntaje_obtenido) VALUES (8, 3, 2, 8.0);
INSERT INTO resultado_competencia (id, id_cuestionario, id_competencia, puntaje_obtenido) VALUES (9, 3, 3, 7.5);
INSERT INTO resultado_competencia (id, id_cuestionario, id_competencia, puntaje_obtenido) VALUES (10, 8, 1, 10.0);
INSERT INTO resultado_competencia (id, id_cuestionario, id_competencia, puntaje_obtenido) VALUES (11, 8, 2, 9.5);
INSERT INTO resultado_competencia (id, id_cuestionario, id_competencia, puntaje_obtenido) VALUES (12, 8, 3, 9.3);
INSERT INTO resultado_competencia (id, id_cuestionario, id_competencia, puntaje_obtenido) VALUES (13, 9, 1, 8.5);
INSERT INTO resultado_competencia (id, id_cuestionario, id_competencia, puntaje_obtenido) VALUES (14, 9, 2, 5.5);
INSERT INTO resultado_competencia (id, id_cuestionario, id_competencia, puntaje_obtenido) VALUES (15, 9, 3, 5.5);
INSERT INTO resultado_competencia (id, id_cuestionario, id_competencia, puntaje_obtenido) VALUES (16, 11, 1, 8.5);
INSERT INTO resultado_competencia (id, id_cuestionario, id_competencia, puntaje_obtenido) VALUES (17, 11, 2, 9.0);
INSERT INTO resultado_competencia (id, id_cuestionario, id_competencia, puntaje_obtenido) VALUES (18, 11, 4, 9.0);
INSERT INTO resultado_competencia (id, id_cuestionario, id_competencia, puntaje_obtenido) VALUES (19, 12, 1, 7.0);
INSERT INTO resultado_competencia (id, id_cuestionario, id_competencia, puntaje_obtenido) VALUES (20, 12, 2, 7.5);
INSERT INTO resultado_competencia (id, id_cuestionario, id_competencia, puntaje_obtenido) VALUES (21, 12, 4, 6.0);

-- Los ids se insertaron explícitos: se avanzan las secuencias para que los próximos INSERT de la aplicación no choquen.
SELECT setval(pg_get_serial_sequence('empresa', 'id'), (SELECT MAX(id) FROM empresa));
SELECT setval(pg_get_serial_sequence('competencia', 'id'), (SELECT MAX(id) FROM competencia));
SELECT setval(pg_get_serial_sequence('factor', 'id'), (SELECT MAX(id) FROM factor));
SELECT setval(pg_get_serial_sequence('pregunta', 'id'), (SELECT MAX(id) FROM pregunta));
SELECT setval(pg_get_serial_sequence('opcion_de_respuesta', 'id'), (SELECT MAX(id) FROM opcion_de_respuesta));
SELECT setval(pg_get_serial_sequence('items_respuesta', 'id'), (SELECT MAX(id) FROM items_respuesta));
SELECT setval(pg_get_serial_sequence('puesto', 'id'), (SELECT MAX(id) FROM puesto));
SELECT setval(pg_get_serial_sequence('puesto_competencia', 'id'), (SELECT MAX(id) FROM puesto_competencia));
SELECT setval(pg_get_serial_sequence('evaluacion', 'id'), (SELECT MAX(id) FROM evaluacion));
SELECT setval(pg_get_serial_sequence('cuestionario', 'id'), (SELECT MAX(id) FROM cuestionario));
SELECT setval(pg_get_serial_sequence('respuesta_cuestionario', 'id'), (SELECT MAX(id) FROM respuesta_cuestionario));
SELECT setval(pg_get_serial_sequence('resultado_competencia', 'id'), (SELECT MAX(id) FROM resultado_competencia));

COMMIT;
