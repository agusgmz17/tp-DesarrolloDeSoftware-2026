# CU028 – Emitir orden de mérito (API REST)

Solo perfil **CONSULTOR**. Código de negocio: `GestorOrdenMerito` (sin estado: se pueden emitir reportes en paralelo). Controlador: `OrdenMeritoApiController`.

| Método | Ruta | Paso del CU | Descripción |
|---|---|---|---|
| GET | `/api/orden-merito/puestos?codigo=&puesto=&empresa=` | 3–4 | Puestos que contienen los textos (sin distinguir mayúsculas). Al menos un criterio, si no `400`. Cada puesto trae `cantidadCandidatos` y `evaluacionesCompletas`. |
| GET | `/api/orden-merito/puestos/{id}/evaluaciones` | 5–6 | Evaluaciones del puesto (`id`, `fechaCreacion`, `cantidadCandidatos`, `cuestionariosCompletos`, `completa`). `409` si no tiene ninguna (FA 6.A). |
| POST | `/api/orden-merito/puestos/{id}` | 6–7 | Emite el reporte. Cuerpo `{ "idsEvaluaciones": [1,2] }`; lista vacía, ausente o sin cuerpo = **TODAS**. |

`ReporteOrdenMeritoDTO`: `puesto`, `evaluaciones`, `fechaEmision`, `aprobados`, `noAlcanzaron`, `restoPorEstado[{estado, candidatos}]`.

## Reglas
- **Orden de mérito (`aprobados`)**: cuestionarios `COMPLETO` cuyo resultado en **cada** competencia del puesto alcanza su `ponderacionRequerida`. Orden: puntaje general descendente, desempate por apellido y nombre.
- **`noAlcanzaron`**: `COMPLETO` que no alcanzan alguna competencia (también si falta el resultado). Cada candidato informa `competenciasNoAlcanzadas`.
- **`restoPorEstado`**: el resto, agrupado por estado (`ACTIVO`, `EN_PROCESO`, `INCOMPLETO`, `SIN_CONTESTAR`), sin grupos vacíos.
- `puntajeObtenido` solo se informa si el cuestionario está `COMPLETO` (observación 1).
- Datos adicionales: `fechaInicio`, `fechaFin`, `cantidadAccesos` y `fechaUltimoCambioEstado`; la pantalla muestra fin si está completo y último cambio de estado si no (observación 2).

## Errores
`400` sin criterios, puesto inexistente/eliminado o evaluación que no es del puesto · `409` puesto sin evaluaciones · `401`/`403` sin sesión o con perfil CANDIDATO.

## Cambios respecto de la versión Thymeleaf
- Se eliminaron `OrdenMeritoController`, las 3 plantillas y los 3 métodos de `GestorEvaluacion` (ahora en `GestorOrdenMerito`).
- Antes el umbral era el **promedio** de las ponderaciones requeridas contra el puntaje general; ahora se exige cada competencia, como pide el CU.
- Antes solo se podían elegir evaluaciones donde **todos** los cuestionarios estuvieran completos, lo que hacía imposible mostrar "el resto agrupado por estado". Ahora se listan todas las evaluaciones del puesto y 6.A se dispara cuando no hay ninguna.

## Pendiente / decisiones abiertas
- El CU pide "Último ingreso" para cuestionarios incompletos; la entidad no guarda ese dato, se usa `fechaCambioEstado`. Si se quiere exacto hay que agregar un campo en `Cuestionario`.
- Falta quitar el link "Orden de Méritos" de `templates/index.html` (Thymeleaf) cuando se retire la UI vieja.
- Imprimir usa `window.print()` del navegador (la barra superior se oculta al imprimir).
