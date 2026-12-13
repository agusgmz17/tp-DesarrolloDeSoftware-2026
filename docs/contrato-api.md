# Contrato de API

Fuente: enunciado de Diseño de Sistemas (versión vigente de cada CU). Las decisiones de diseño se marcan como **Decidido**. Los CU 025, 026 y 028 tienen su propio documento en esta carpeta.

## Ya disponible (base común)

- `GET /api/auth/sesion` → `{ "autenticado": bool, "rol": "CONSULTOR"|"CANDIDATO"|null, "usuario": string|null }`
- `POST /api/auth/logout` → `204`
- `SesionActual` (`api/.../web`) es el único lugar donde se lee/escribe la sesión: `iniciarConsultor(session, nombre)` y `iniciarCandidato(session, idCuestionario)`.
- Errores: lanzar `IllegalArgumentException` (→ 400) o `IllegalStateException` (→ 409) con un mensaje redactado para el usuario; `GlobalExceptionHandler` arma el `ApiError`.
- Front: `api.get/post/upload` en `lib/api.ts`, `useAuth().refrescar()` después de un login, componentes `Alerta` y `Cargando`.

## CU001 – Autenticar usuario

### `POST /api/auth/consultor` — listo
Body: `{ "usuario": string, "contrasenia": string }`
- Valida contra el LDAP (`ServicioAutenticacionLDAP`) y que exista en `Usuario` (`GestorAutenticacion.autenticarUsuario`).
- OK → `SesionActual.iniciarConsultor(...)` y devuelve `SesionDTO`.
- Error → mensaje exacto del CU: **"El usuario o la contraseña no son válidos"**.
- Requisitos especiales: usuario siempre en mayúsculas (máx. 15 caracteres), contraseña máx. 20, contraseña enmascarada en el front.
- Decidido: usuario normalizado a mayúsculas en el backend (`GestorAutenticacion.normalizarUsuario`); el mock LDAP y el seed pasaron a `CONSULTOR`. Si una BD ya existente tenía el usuario `consultor`, queda como fila huérfana y se puede borrar.
- Decidido: se corrige el diagrama; `Usuario` se identifica por `nombreUsuario` (clave natural), sin `id` ni `tipoUsuario`. Hay un solo perfil de usuario del sistema (el consultor); el candidato no es un `Usuario`, ingresa con documento y clave de ingreso (CU026). Agregar esos atributos obligaría a migrar la tabla sin ganar nada.
- La validación contra el LDAP pasa por `AdaptadorServicioAutenticacionLDAP` (patrón Adapter) sobre un `DirectorioLdap` simulado (`CONSULTOR` / `1234`).

### `POST /api/auth/candidato` — listo
Body: `{ "tipoDocumento": string, "nroDocumento": string, "clave": string }`
- Reutiliza `GestorCuestionarios.validarIngresoCandidato` (ya implementado en CU026).
- OK → `SesionActual.iniciarCandidato(session, cuestionario.getId())`.
- Error → **"Los datos ingresados no son válidos o no existe un cuestionario para el Candidato"**.
- Decidido: dato inválido/inexistente → 401 con el mensaje del CU (el controlador traduce la `IllegalArgumentException`); cuestionario vencido o con accesos excedidos → 409 con el mensaje del gestor.
- Tras el login el front va a `/cuestionario` (CU026, ver [`api-cu026-completar-cuestionario.md`](api-cu026-completar-cuestionario.md)).

### Front
- `app/consultor/login` y `app/candidato/login`. Tras el login: `await refrescar()` y `router.push("/menu")` (consultor) o a la pantalla del cuestionario (candidato).
- Al fallar: mostrar `Alerta tipo="error"` y blanquear los campos (flujos 3.A.2.4 y 5.A.3).
- Botón Salir: ya está en `BarraSuperior`.

## CU006 – Importar candidatos

### `POST /api/candidatos/importar` (multipart)
Parte `archivo`: CSV con separador `;`, primera fila con los nombres de columnas.

| Columna | Notas |
|---|---|
| Nro candidato | **clave única** de cada fila |
| Apellido, Nombre | |
| Nro documento | |
| Tipo documento | DNI, LE, LC, PP |
| Fecha de nacimiento | `aaaa-mm-dd` |
| Género | H / M |
| Nacionalidad, Email, Escolaridad | |
| Eliminado | True / False |

Respuesta `200`: `{ "creados": n, "actualizados": n, "eliminados": n }`.
- Nuevo `nroCandidato` → crea; existente → actualiza; `Eliminado=True` → baja lógica (`Candidato.eliminado`).
- Archivo vacío, columnas faltantes o fila inválida → `400` indicando fila y motivo. Sobre 10 MB → `413` (ya manejado).
- **Todo o nada:** si alguna fila es inválida, no se importa ninguna y se devuelve `400` con el detalle fila por fila (el parser valida todo el archivo antes de tocar la base).
- **Eliminados:** cuenta solo los candidatos que estaban activos; una baja de un candidato inexistente o ya dado de baja se ignora. Una fila con `Eliminado=True` solo necesita el `Nro de candidato` y el resto de las columnas puede venir vacío sin validarse.
- **Reactivación:** si un candidato dado de baja vuelve con `Eliminado=False`, se reactiva y cuenta como actualizado.
- Diseño: en el diagrama de clases `GestorCandidatos.importarCandidatos(): void` no recibe nada; cambiarlo a `importarCandidatos(archivo): ResultadoImportacionDTO` y actualizar el diagrama (el enunciado pide cumplir con el diseño).
- El diagrama de despliegue muestra el intercambio de CSV por HTTPS/SFTP con el sistema de candidatos, pero el CU pide elegir un archivo local: se implementa la carga del archivo.

### Front
- `app/(consultor)/candidatos/importar`: selector de archivo `.csv`, botón Importar, **reloj o barra de progreso** mientras dura (`Cargando`), mensaje de éxito con las tres estadísticas y botón Aceptar que vuelve al menú, botón Cancelar en cualquier paso.


## CU020 – Gestionar preguntas y CU023 – Dar de baja pregunta (migrados a REST)

Código de negocio en `GestorPreguntas`; la interfaz es `app/(consultor)/preguntas` (Next.js).

### `GET /api/preguntas?competencia=&factor=&nombre=`
- Criterio "contiene", sin distinguir mayúsculas. Los tres criterios son opcionales: sin ninguno devuelve todas las preguntas activas.
- `200`: lista de `PreguntaDTO` (`id`, `nombre`, `enunciado`, `descripcion`, `idFactor`, `nombreFactor`, `nombreCompetencia`); lista vacía si no hay coincidencias.

## CU021 – Dar de alta pregunta y CU022 – Modificar pregunta

`GestorPreguntas` es el *observable* del patrón Observer: tras cada alta, modificación o baja notifica un `EventoPregunta`; `AuditoriaPreguntaObserver` lo recibe y registra la operación (`ALTA Pregunta`, `MODIFICACION Pregunta`, `BAJA Pregunta`) con el usuario de la sesión.

### `GET /api/preguntas/{id}`
- Pregunta activa con competencia, factor y `respuestas[]` ordenadas (`id` del ítem, `orden`, `ponderacion`, `idOpcionRespuesta`, `descripcion` = nombre de la opción).
- `404` si no existe o está eliminada.

### `POST /api/preguntas` (CU021)
Body: `{ "idFactor": number, "nombre", "enunciado", "descripcion"?, "respuestas": [ { "orden"?, "idOpcionRespuesta": number, "ponderacion": number } ] }`
- Normaliza a mayúsculas. Obligatorios: factor, nombre, enunciado y al menos una opción con su ponderación. Máximos: nombre 100, enunciado 255, descripción 255 caracteres.
- Ponderaciones ≥ 0 y **suma exacta 10**; no se repite una opción. `idOpcionRespuesta` es la **opción**, no el id del ítem.
- `201`: `PreguntaDTO` creada. `400`: omisiones, excesos o ponderaciones (todas en `detalles`). `404`: factor u opción inexistentes o eliminados. `409`: ya existe una pregunta activa con ese nombre y/o enunciado **en el mismo factor**.

### `PUT /api/preguntas/{id}` (CU022)
- Mismo body y mismas validaciones que el alta; competencia y factor son de solo lectura (se ignora `idFactor`). La unicidad excluye a la propia pregunta.
- Las opciones que ya existen se actualizan (orden y ponderación), las nuevas se agregan y las que no vienen se quitan.
- `409` si se intenta quitar una opción que ya fue elegida en algún cuestionario (no se puede borrar sin romper el historial de respuestas).
- `200`: `PreguntaDTO` actualizada. `404`: pregunta inexistente o eliminada.

### Red de seguridad
- Una `DataIntegrityViolationException` no prevista se traduce a `409` (no a `500`) con un mensaje genérico.

### `DELETE /api/preguntas/{id}`
- Baja lógica + registro de auditoría con el usuario de la sesión (`GestorAuditoria`).
- `200`: `{ "nombre": "...", "mensaje": "Los datos de la pregunta {nombre} han sido eliminados del sistema." }`
- `404` si la pregunta no existe o ya estaba eliminada (`RecursoNoEncontradoException`).

### Front
- `app/(consultor)/preguntas`: criterios, grilla con selección, diálogo de confirmación (`components/Dialogo.tsx`), cartel de éxito y refresco de la grilla. **Nuevo** (CU021) abre `preguntas/nueva` y **Modificar** (CU022) abre `preguntas/{id}/editar`.

## CU009 – Dar de alta puesto o función

### `GET /api/puestos`
- Lista los puestos activos (`eliminado = false`) como `PuestoDTO` (`id`, `codigo`, `nombrePuesto`, `descripcion`, `empresa`, `competencias[]` con `idCompetencia`, `nombreCompetencia`, `ponderacionRequerida`).

### `POST /api/puestos`
Body: `{ "codigo", "nombrePuesto", "descripcion", "empresa", "competencias": [ { "idCompetencia": number, "ponderacionRequerida": number } ] }`
- Normaliza los textos a mayúsculas (`trim().toUpperCase()`). Código, nombre, descripción y empresa son obligatorios; hace falta al menos una competencia.
- Cada competencia puede figurar una sola vez y su ponderación va de 0 a 10.
- La empresa se identifica por razón social (sin distinguir mayúsculas); si no existe, se crea.
- `201`: devuelve el `PuestoDTO` creado con su `id`.
- `400`: omisiones, competencia sin seleccionar, repetida o ponderación fuera de rango (`ValidacionException`, todas las omisiones en `detalles`).
- `404`: alguna competencia no existe o está eliminada (`RecursoNoEncontradoException`).
- `409`: ya existe un puesto activo con ese código y/o ese nombre (`IllegalStateException`; el mensaje dice cuál).

### Front
- `app/(consultor)/puestos/nuevo`: formulario con grilla de competencias y ponderaciones, `Alerta` con omisiones y `Dialogo` final ("¿Desea cargar otro? SI / NO"). Habilitada en `lib/menu.ts`.

## CU024 – Gestionar opciones de respuesta y CU029 – Dar de alta opción de respuesta

Código de negocio en `GestorOpcionesRespuesta`; el alta usa `OpcionDeRespuestaBuilder` (patrón Builder).

### `GET /api/opciones-respuesta?nombre=`
- Lista las opciones activas ordenadas por nombre. Con `nombre` filtra por criterio "contiene", sin distinguir mayúsculas; sin `nombre` devuelve todas.
- `200`: lista de `OpcionDeRespuestaDTO` (`id`, `nombre`, `descripcion`); vacía si no hay coincidencias.

### `POST /api/opciones-respuesta`
Body: `{ "nombre": string, "descripcion": string }`
- Normaliza a mayúsculas; nombre y descripción son obligatorios.
- `201`: devuelve la `OpcionDeRespuestaDTO` creada.
- `400`: omisiones (`ValidacionException`).
- `409`: ya existe una opción activa con ese nombre (`IllegalStateException`).

### Front
- `app/(consultor)/opciones-respuesta`: búsqueda por nombre, grilla y botón **Nuevo**; `app/(consultor)/opciones-respuesta/nueva`: alta con `Dialogo` final ("¿Desea cargar otra? SI / NO"). Habilitada en `lib/menu.ts` como CU024.

## CU013 – Dar de alta competencia

### `GET /api/competencias`
- Devuelve la lista de competencias activas (`eliminado = false`) en formato `CompetenciaDTO` (`id`, `codigo`, `nombre`, `descripcion`).

### `POST /api/competencias`
Body: `{ "codigo": string, "nombre": string, "descripcion": string }`
- Normaliza `codigo`, `nombre` y `descripcion` a mayúsculas (`trim().toUpperCase()`).
- `201`: devuelve la `CompetenciaDTO` creada con su `id`.
- `400`: campos obligatorios vacíos (`ValidacionException`, lista todas las omisiones en `detalles`).
- `409`: código y/o nombre ya existente en una competencia activa (`IllegalStateException`).

### Front
- `app/(consultor)/competencias/nueva`: formulario en mayúsculas, validaciones, `Alerta` con omisiones y `Dialogo` final ("¿Desea cargar otra? SI / NO"). Habilitada en `lib/menu.ts`.

## CU017 – Dar de alta factor

### `GET /api/factores?idCompetencia=`
- Lista los factores activos (`FactorDTO`: `id`, `codigo`, `nombre`, `descripcion`, `nroOrden`, `idCompetencia`, `nombreCompetencia`).
- Si se envía `idCompetencia`, filtra por esa competencia ordenados por `nroOrden` ascendente.

### `POST /api/factores`
Body: `{ "codigo": string, "nombre": string, "descripcion": string, "nroOrden": number, "idCompetencia": number }`
- Normaliza los campos de texto a mayúsculas y valida `nroOrden > 0`.
- `201`: devuelve el `FactorDTO` creado.
- `400`: omisiones o `nroOrden` inválido (`ValidacionException`).
- `404`: la competencia seleccionada no existe o está eliminada (`RecursoNoEncontradoException`).
- `409`: código duplicado, nombre duplicado o `nroOrden` repetido dentro de la misma competencia (`IllegalStateException`).

### Front
- `app/(consultor)/factores/nuevo`: selector de competencias activas (`GET /api/competencias`), validaciones, `Alerta` y `Dialogo` final ("¿Desea cargar otro? SI / NO"). Habilitada en `lib/menu.ts`.

## CU025, CU026 y CU028

Documentados en su propio archivo (rutas, reglas, errores y decisiones abiertas):

- CU025 – Evaluar candidatos: [`api-cu025-evaluar-candidatos.md`](api-cu025-evaluar-candidatos.md)
- CU026 – Completar cuestionario: [`api-cu026-completar-cuestionario.md`](api-cu026-completar-cuestionario.md)
- CU028 – Emitir orden de mérito: [`api-cu028-orden-merito.md`](api-cu028-orden-merito.md)

Regla común a CU025/CU026: todos los cuestionarios de una evaluación se basan en el mismo modelo. El primer candidato que inicia su cuestionario sortea 2 preguntas por factor y arma los bloques; los siguientes reciben esas mismas preguntas y bloques (`GestorCuestionarios.iniciarCuestionario`, con bloqueo de la evaluación para evitar que dos candidatos sorteen a la vez).
