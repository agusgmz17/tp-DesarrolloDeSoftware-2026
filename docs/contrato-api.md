# Contrato de API – CU001 y CU006

Fuente: enunciado de Diseño de Sistemas (CU001 v1.1 y CU006 v1.1). Lo marcado **(decidir)** es una decisión que hay que tomar entre los dos antes de implementar.

## Ya disponible (base común)

- `GET /api/auth/sesion` → `{ "autenticado": bool, "rol": "CONSULTOR"|"CANDIDATO"|null, "usuario": string|null }`
- `POST /api/auth/logout` → `204`
- `SesionActual` (`api/.../web`) es el único lugar donde se lee/escribe la sesión: `iniciarConsultor(session, nombre)` y `iniciarCandidato(session, idCuestionario)`.
- Errores: lanzar `IllegalArgumentException` (→ 400) o `IllegalStateException` (→ 409) con un mensaje redactado para el usuario; `GlobalExceptionHandler` arma el `ApiError`.
- Front: `api.get/post/upload` en `lib/api.ts`, `useAuth().refrescar()` después de un login, componentes `Alerta` y `Cargando`.

## CU001 – Autenticar usuario

### `POST /api/auth/consultor`
Body: `{ "usuario": string, "contrasenia": string }`
- Valida contra el LDAP (`ServicioAutenticacionLDAP`) y que exista en `Usuario` (`GestorAutenticacion.autenticarUsuario`).
- OK → `SesionActual.iniciarConsultor(...)` y devuelve `SesionDTO`.
- Error → mensaje exacto del CU: **"El usuario o la contraseña no son válidos"**.
- Requisitos especiales: usuario siempre en mayúsculas (máx. 15 caracteres), contraseña máx. 20, contraseña enmascarada en el front.
- **(decidir)** Hoy el mock LDAP y el seed usan `consultor` en minúscula; con la regla de mayúsculas habría que pasar a `CONSULTOR` en `ServicioAutenticacionLDAPMock` y en `DataLoader`.
- **(decidir)** El diagrama de clases y el E-R tienen `Usuario.id` y `tipoUsuario`; la entidad actual solo tiene `nombreUsuario`. Si se agregan, actualizar el diagrama o el código para que coincidan.

### `POST /api/auth/candidato`
Body: `{ "tipoDocumento": string, "nroDocumento": string, "clave": string }`
- Reutiliza `GestorCuestionarios.validarIngresoCandidato` (ya implementado en CU026).
- OK → `SesionActual.iniciarCandidato(session, cuestionario.getId())`.
- Error → **"Los datos ingresados no son válidos o no existe un cuestionario para el Candidato"**.
- **(decidir)** Hoy esa validación lanza `IllegalArgumentException` (400); para un login lo natural es 401. Se puede traducir en el controlador.

### Front
- `app/consultor/login` y `app/candidato/login` (hoy son stubs). Tras el login: `await refrescar()` y `router.push("/menu")` (consultor) o a la pantalla del cuestionario (candidato).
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
- `app/(consultor)/candidatos/importar` (hoy stub): selector de archivo `.csv`, botón Importar, **reloj o barra de progreso** mientras dura (`Cargando`), mensaje de éxito con las tres estadísticas y botón Aceptar que vuelve al menú, botón Cancelar en cualquier paso.
- Al terminar, poner `disponible: true` en `lib/menu.ts`.

## Reparto sugerido

| | Persona A | Persona B |
|---|---|---|
| Backend | CU001: controlador, normalización, `tipoUsuario`, tests de `GestorAutenticacion` | CU006: `GestorCandidatos`, parser CSV, controlador, tests |
| Frontend | Login consultor y candidato | Pantalla de importación |
| Patrones (4 en total, a repartir) | p. ej. Adapter para el LDAP | p. ej. Strategy para el parser de importación |
