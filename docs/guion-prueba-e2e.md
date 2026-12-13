# Guion de prueba punta a punta

Recorrido completo desde una base nueva, en el orden en que los casos de uso se alimentan entre sí. Cada paso dice qué hacer y qué se debe ver. Si algo no coincide, anotar el paso, el mensaje y la respuesta de la pestaña *Network* del navegador.

## 0. Preparación (una sola vez)

1. Base vacía con los scripts (sin `ddl-auto` creando nada antes):
   ```bash
   dropdb -U postgres --if-exists capital_humano && createdb -U postgres capital_humano
   psql -U postgres -d capital_humano -v ON_ERROR_STOP=1 -f db/esquema.sql
   psql -U postgres -d capital_humano -v ON_ERROR_STOP=1 -f db/datos.sql
   ```
2. Controles rápidos en la base (ver sección 14 para más):
   ```sql
   select count(*) from pregunta;                                   -- 17
   select id_pregunta, sum(ponderacion) from items_respuesta group by 1 having sum(ponderacion) <> 10;  -- 0 filas
   select count(*) from respuesta_cuestionario where id_cuestionario = 5;   -- 4
   ```
3. Backend: `cd api && ./mvnw spring-boot:run` (puerto 8080; sin errores de arranque y `DataLoader` no debe cargar nada porque ya hay datos).
4. Frontend: `cd frontend && npm install && npm run dev` y abrir `http://localhost:3000`.
5. Usar una ventana normal para el consultor y una **ventana privada** para el candidato (comparten cookie de sesión si no).

> Los cuestionarios ACTIVO de `datos.sql` vencen a los 15 días de creados (fechas relativas a `NOW()`), así que cargar los datos el mismo día de la prueba.

## 1. CU001 – Login del consultor
1. Ingresar con usuario `CONSULTOR` y clave incorrecta → mensaje de credenciales inválidas, sin entrar.
2. Dejar un campo vacío → mensaje de campo obligatorio.
3. `CONSULTOR` / `1234` → entra al menú con las opciones del consultor.
4. Escribir a mano `/preguntas` en una ventana sin sesión → redirige al login.

## 2. CU013 y CU017 – Competencia y factor
1. **Alta de competencia** con datos nuevos (código `ADAP`, nombre `ADAPTABILIDAD`) → éxito. Repetir el mismo código o nombre → error de duplicado (409). Dejar campos obligatorios vacíos → listado de omisiones.
2. **Alta de factor** sobre `ADAPTABILIDAD` (código `ADAP-1`, nombre `MANEJO DEL CAMBIO`, orden 1) → éxito. Repetir el orden dentro de la competencia → error.

## 3. CU024 y CU029 – Opciones de respuesta
1. Buscar sin texto → lista todas las opciones (las del seed más las nuevas).
2. Buscar `siempre` o parte de un nombre → filtra sin distinguir mayúsculas; un texto inexistente → lista vacía.
3. **Alta**: crear tres opciones nuevas, por ejemplo `TOTALMENTE DE ACUERDO`, `PARCIALMENTE DE ACUERDO`, `EN DESACUERDO`. Repetir un nombre → 409. Vacíos → omisiones.

## 4. CU021 – Alta de pregunta
Se necesitan **al menos 2 preguntas activas por factor** para que una competencia pueda evaluarse. Crear 2 preguntas sobre el factor `MANEJO DEL CAMBIO`:
1. Elegir competencia `ADAPTABILIDAD` → se cargan sus factores; elegir el factor.
2. Nombre `CAMBIO DE PRIORIDADES`, enunciado `¿Cómo reacciona ante un cambio de prioridades?`; agregar las 3 opciones nuevas con ponderaciones `4`, `3`, `2` → error: **la suma debe ser 10**. Corregir a `8`, `2`, `0` → alta correcta.
3. Repetir exactamente el mismo nombre en el mismo factor → 409.
4. Crear una segunda pregunta (`ADAPTACIÓN A HERRAMIENTAS`) con otras ponderaciones válidas (`9`, `1`, `0`).
5. Dejar sin opciones, o con una opción repetida → mensajes de validación.

## 5. CU020 y CU022 – Buscar y modificar pregunta
1. Buscar sin criterios → lista todas las preguntas activas. Buscar por competencia `equipo`, por factor y por nombre → filtros "contiene".
2. Modificar la pregunta **1** (`Actividad Fin-Comienzo`): las ponderaciones sembradas son `9`, `0`, `1` y suman 10.
   - Cambiar el nombre → guarda. Competencia y factor no se pueden editar.
   - Poner `9`, `2`, `1` (suma 12) → error de suma.
   - Poner `8`, `1`, `1` → guarda.
3. **Opción ya respondida**: en la pregunta 1, quitar la primera opción (`LA TAREA SUCESORA SOLO INICIA…`), que ya eligió el candidato `004` en su cuestionario en proceso → error 409 "ya fue elegida en cuestionarios de candidatos". Lo mismo con la primera opción de la pregunta 2.
4. Modificar una de las preguntas creadas en el paso 4 (que nadie respondió): quitar una opción y ajustar las otras para sumar 10 → guarda.

## 6. CU023 – Baja de pregunta
1. Seleccionar una pregunta **creada en el paso 4** (no las del seed 1, 2, 7 u 8, que usa el cuestionario en proceso) → diálogo de confirmación → cancelar no hace nada; confirmar muestra "Los datos de la pregunta … han sido eliminados del sistema" y desaparece de la grilla.
2. Para tener 2 preguntas por factor en el paso 9, **crear otra** pregunta en el mismo factor si se dio de baja una.
3. Verificar la auditoría: `select * from registro_auditoria order by id;` → un renglón por cada alta, modificación y baja hechos, con usuario `CONSULTOR`.

## 7. CU009 – Alta de puesto
1. Código `C006`, nombre `ANALISTA FUNCIONAL`, descripción cualquiera, empresa nueva `EMPRESA DE PRUEBA S.A.`; agregar competencias `GESTIÓN DE PROYECTOS` (ponderación 7) y `ADAPTABILIDAD` (6) → éxito y diálogo "¿Desea cargar otro?".
2. Repetir código `C001` o el nombre de un puesto existente → 409.
3. Ponderación fuera de 0–10, competencia repetida o sin competencias → mensajes de validación.

## 8. CU006 – Importar candidatos
Archivos en `db/`:
1. `candidatos-ejemplo.csv` → informa **2 creados** (016, 017) y **1 actualizado** (001).
2. `candidatos-bajas.csv` → **2 eliminados** (016 y 017 pasan a baja lógica).
3. `candidatos-invalido.csv` → rechaza el archivo y lista los errores por línea (tipo de documento, fecha, género, email, nacimiento futuro, número duplicado); no se guarda nada.
4. Un archivo que no sea `.csv` o vacío → mensaje de archivo inválido.
5. Volver a importar `candidatos-ejemplo.csv` para dejar 016 y 017 disponibles.

## 9. CU025 – Evaluar candidatos
Candidatos libres en el seed: `002` Lopez Denis (cuestionario sin contestar), `013` Silva Martina, `014` Castro Tomas.
1. Buscar por apellido `Lopez` y agregar al carrito `002` y `005`. Validar → **409**: `005` (Marcos Lopez) tiene un cuestionario ACTIVO. Quitarlo.
2. Buscar y agregar `013` y `014`; seguir con el puesto **C001 – Analista Programador Senior** → muestra sus competencias y ponderaciones requeridas (8, 7, 6).
3. Generar claves → una clave de 8 caracteres por candidato; **anotarlas**.
4. Confirmar y guardar → "Evaluación generada"; **exportar** → se descarga un `.xls` con nombre `aaaa-mm-dd-hh-mm-Analista_Programador_Senior.xls` y las claves.
5. Evaluar de nuevo a `013` → bloqueado (ya tiene un cuestionario ACTIVO).

## 10. CU026 – Completar cuestionario (ventana privada)
1. Con `013` (DNI `43110022`) y clave **errónea** → error. Con un tipo de documento equivocado → error.
2. **Cuestionario vencido**: `DNI 35999888` clave `Venc1234` → mensaje de cuestionario vencido (pasa a SIN_CONTESTAR).
3. **Cuestionario completo**: `DNI 40321569` clave `RdigVeR1` → rechazado.
4. **Retomar**: `DNI 34124521` clave `XyZ98765` (candidata `004`, EN_PROCESO) → entra directo al **bloque 2** (el 1 ya está contestado).
5. **Cuestionario nuevo** con `013` y la clave generada: instrucciones → iniciar. Contestar el bloque 1; dejar un bloque a medias, cerrar la pestaña y volver a ingresar con la misma clave → continúa en el bloque pendiente (cuenta un acceso más).
6. Intentar avanzar sin contestar todas las preguntas del bloque → mensaje de campos obligatorios.
7. Contestar todos los bloques **eligiendo siempre la mejor opción** (la de mayor puntaje: la mayor ponderación sembrada es 9) → pantalla de fin y estado COMPLETO.
8. Con `014` (nueva ventana privada) ingresar y empezar: **debe ver las mismas preguntas y los mismos bloques que `013`** (mismo modelo por evaluación). Contestar eligiendo siempre la peor opción → COMPLETO con puntaje bajo.
9. Volver a ingresar con `013` → rechazado (ya completó).

## 11. CU028 – Orden de mérito
1. Buscar puestos por código `C001` y entrar.
2. **Todas las evaluaciones** (sin seleccionar ninguna): primero aprobados, por puntaje descendente: `007` Martinez (9.6), `001` Lopez (9.0), `006` Fernandez (8.3) y `013` Silva con el puntaje de las mejores opciones; `003` García (7.2) figura entre los que **no alcanzaron** (Gestión 6.0 < 8.0), y `014` también si eligió las peores opciones. Los demás se agrupan por estado (INCOMPLETO, EN_PROCESO, ACTIVO, SIN_CONTESTAR).
3. Seleccionar **solo la evaluación 2** → solo aparecen `007`, `009` y `010`.
4. Buscar sin ningún criterio → "Debe completarse al menos un criterio de búsqueda". Buscar `C004` → aparece con 0 candidatos y 0 evaluaciones completas.

## 12. Sesión y roles
1. Con la sesión de candidato abierta, entrar a `/menu` o `/preguntas` → no debe dejar (403/redirección).
2. Con la sesión de consultor, entrar a `/cuestionario` → no debe dejar.
3. Cerrar sesión y usar el botón *Atrás* → vuelve a pedir login.

## 13. Cierre
- Backend sin trazas de error (`ERROR`) en la consola durante todo el recorrido.
- En el navegador, sin errores rojos en la consola.
- `./mvnw test` verde y JaCoCo ≥ 80 % en 3 gestores (`api/target/site/jacoco/index.html`).

## 14. Consultas de control

```sql
-- estados de los cuestionarios
select estado, count(*) from cuestionario group by 1 order by 1;

-- mismo modelo por evaluación: las preguntas de 013 y 014 deben ser idénticas (0 filas = OK)
select a.numero_bloque, a.id_pregunta from respuesta_cuestionario a
 join cuestionario ca on ca.id = a.id_cuestionario
where ca.id = :id_cuestionario_013
except
select b.numero_bloque, b.id_pregunta from respuesta_cuestionario b
where b.id_cuestionario = :id_cuestionario_014;

-- puntajes calculados al completar
select c.id, c.estado, c.puntaje_obtenido, rc.id_competencia, rc.puntaje_obtenido
  from cuestionario c left join resultado_competencia rc on rc.id_cuestionario = c.id
 where c.id > 15 order by c.id;

-- auditoría de preguntas
select * from registro_auditoria order by id;
```

## Si la base ya estaba cargada con las ponderaciones viejas (suma 15)

Hasta esta corrección, las 17 preguntas del seed tenían ponderaciones `10 / 0 / 5` (suma 15) y no se podían modificar. Sin recrear la base:

```sql
update items_respuesta
   set ponderacion = case ponderacion when 10 then 9 when 5 then 1 else ponderacion end
 where id_pregunta <= 17;
```
