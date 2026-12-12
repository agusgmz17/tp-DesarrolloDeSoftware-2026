# CU025 – Evaluar candidatos (API REST)

Solo perfil **CONSULTOR**. Código de negocio: `GestorEvaluacion` (sin estado). Controladores: `EvaluacionApiController` y, para la búsqueda, `CandidatoApiController`.

**Diseño sin estado.** El carrito "Candidatos a evaluar" vive en el front. Cada llamada recibe lo que necesita y el servidor lo vuelve a validar, así que dos consultores pueden evaluar a la vez (antes `GestorEvaluacion` guardaba el flujo en campos del singleton y se pisaban).

| Método | Ruta | Paso del CU | Descripción |
|---|---|---|---|
| GET | `/api/candidatos?apellido=&nombre=&nroCandidato=` | 3 | Candidatos vigentes que contienen los textos (sin filtros: todos). |
| POST | `/api/evaluaciones/validar-candidatos` | 4.A, 6 | Cuerpo `{ "nrosCandidato": [...] }`. `400` si no hay candidatos; `409` si alguno tiene cuestionario ACTIVO o EN_PROCESO (el mensaje los nombra, 6.A). |
| GET | `/api/evaluaciones/puestos` | 8 | Puestos vigentes con su empresa. |
| GET | `/api/evaluaciones/puestos/{id}/competencias` | 9, 9.A | Competencias con `ponderacionRequerida`. `409` nombrando las competencias que no pueden evaluarse. |
| POST | `/api/evaluaciones/claves` | 10, 10.A, 11 | Cuerpo `{ "idPuesto": 1, "nrosCandidato": [...] }`. Devuelve candidatos con clave generada. **No guarda nada.** `400` si falta el puesto. |
| POST | `/api/evaluaciones` | 12–13 | Cuerpo `{ "idPuesto": 1, "candidatos": [{ "nroCandidato", "claveIngreso" }] }`. Crea la evaluación y un cuestionario ACTIVO por candidato. `201` `{ idEvaluacion, candidatos }`. |
| POST | `/api/evaluaciones/{id}/exportar` | 14–17 | Descarga el Excel `aaaa-mm-dd-hh-mm-NombreFunción.xls` (hoja `Candidatos_Claves`). |

## Reglas
- Claves: 8 caracteres, letras y dígitos (al menos uno de cada), sin repetirse dentro de la evaluación. Al finalizar el servidor revalida formato y unicidad, y que los candidatos y las competencias sigan siendo válidos.
- Una competencia es evaluable si tiene **al menos un factor vigente con 2 o más preguntas vigentes** (es lo que sortea `GestorCuestionarios`). Un puesto sin competencias tampoco se puede evaluar.
- El nombre de archivo usa el nombre de la función sin acentos y con `_` en lugar de espacios/signos; se guarda en `Evaluacion.nombreArchivoExcel`.

## Cambios respecto de la versión Thymeleaf
- Se eliminaron `EvaluacionController`, sus 3 plantillas y `CandidatoAEvaluarDTO`; `GestorEvaluacion` se reescribió sin campos de estado.
- Antes la competencia era válida solo si **todos** sus factores tenían 2 preguntas; el CU pide al menos uno.
- Antes la clave podía salir solo con letras, y el Excel se escribía también en el disco del servidor. Ahora se devuelve como descarga y el usuario elige la carpeta.
- El Excel es `.xls` (HSSF) como pide el CU.

## Front
`/evaluaciones`: candidatos (buscar, Agregar/Quitar, Siguiente) → función/puesto (competencias y ponderación; 9.A cierra el CU) → claves (Finalizar/Cancelar) → pregunta de exportar. Si el navegador lo soporta se abre el selector de carpeta; si el usuario lo cancela vuelve a la pregunta (16.A); si no, descarga normal.

## Mismo modelo de cuestionario
El CU pide que todos los cuestionarios de la evaluación se basen en el mismo modelo. `GestorCuestionarios.iniciarCuestionario` lo garantiza: el primer candidato que inicia sortea 2 preguntas por factor y arma los bloques; los siguientes copian esas mismas preguntas y bloques (con las respuestas en blanco). La evaluación se bloquea (`SELECT ... FOR UPDATE`) mientras se decide el modelo, para que dos candidatos que arrancan a la vez no sorteen distinto.

## Pendiente / decisiones abiertas
- Sin pendientes de lógica.
