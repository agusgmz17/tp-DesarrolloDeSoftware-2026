# CU026 – Completar cuestionario (API REST)

Solo perfil **CANDIDATO**. El cuestionario es el que quedó en la sesión al autenticarse (CU001, flujo 3.A); el candidato nunca envía un id de cuestionario. Código de negocio: `GestorCuestionarios`. Controlador: `CuestionarioApiController`.

| Método | Ruta | Paso del CU | Descripción |
|---|---|---|---|
| GET | `/api/cuestionario` | 1 | Datos para las instrucciones (`nombrePuesto`, `estado`). Si `estado = EN_PROCESO` el front salta al bloque pendiente (FA 1.C). |
| POST | `/api/cuestionario/iniciar` | 2–3 | Sortea preguntas (2 por factor con ≥ 2 preguntas), arma bloques y pasa a `EN_PROCESO`. Devuelve el primer bloque. |
| GET | `/api/cuestionario/bloque` | 4 / 1.C | Primer bloque con preguntas sin responder. |
| POST | `/api/cuestionario/bloque` | 5–8 | Guarda las respuestas del bloque. Cuerpo: `{ "numeroBloque": 1, "respuestas": { "<idPregunta>": <idItem> } }`. |

`CuestionarioDTO` del bloque: `idCuestionario`, `nombrePuesto`, `estado`, `cantidadPreguntas`, `bloqueActual`, `totalBloques`, `preguntas[]` (`id`, `nombre`, `enunciado`, `descripcion`, `respuestas[]` con `id`, `orden`, `descripcion`). **La ponderación de las opciones no se envía.**

`POST /api/cuestionario/bloque` responde `{ "finalizado": bool, "mensaje": string|null, "siguiente": CuestionarioDTO|null }`:
- bloque intermedio → `finalizado=false` y `siguiente` con el próximo bloque;
- último bloque → `finalizado=true`, se calculan los resultados por competencia y el cuestionario pasa a `COMPLETO`; `mensaje = "El cuestionario ha sido completado con éxito."`.

## Errores
- `400` faltan respuestas (el mensaje lista TODAS las preguntas sin responder, FA 6.A), opción que no pertenece a la pregunta, o bloque que no es el pendiente (no se puede volver atrás ni saltear).
- `409` el cuestionario ya no está disponible (completo, incompleto, sin contestar) o venció / superó los accesos máximos (precondiciones, FA 1.A y 1.B; vienen del login).
- `401` / `403` sin sesión o con perfil CONSULTOR.

Cancelar (FA 2.A) = `POST /api/auth/logout`.

## Cambios en el gestor respecto de la versión anterior
- `validarIngresoCandidato` ahora es `@Transactional(noRollbackFor = IllegalStateException.class)`: antes el cambio de estado a `INCOMPLETO` / `SIN_CONTESTAR` se perdía por el rollback de la excepción que se lanzaba a continuación.
- Todos los pasos exigen que el cuestionario esté `ACTIVO` o `EN_PROCESO`.
- `guardarRespuestasBloque` valida el bloque pendiente y que cada opción pertenezca a su pregunta.
- `obtenerBloqueActual` ya no expone la ponderación de las opciones.

## Front
`app/(candidato)/cuestionario`: instrucciones (Aceptar / Cancelar), wizard por bloques con barra de avance (Siguiente / Finalizar), error que marca las preguntas sin responder conservando las ya respondidas, cartel de éxito (Aceptar cierra la sesión) y pantalla de aviso cuando el cuestionario venció.

## Pendiente del diseño
El diagrama de clases prevé `finalizarCuestionariosVencidos()` (tarea que cierre cuestionarios vencidos sin esperar a que el candidato ingrese); hoy los vencimientos se detectan solo al ingresar.
