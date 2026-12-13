# TP Desarrollo de Software 2026 – Capit@l Humano

Sistema de gestión de evaluaciones de perfiles. Backend en Spring Boot (`/api`), frontend en Next.js (`/frontend`), base de datos PostgreSQL.

```
api/        Spring Boot 4 · Java 21 · JPA/Hibernate · PostgreSQL
frontend/   Next.js 16 · React 19 · TypeScript · Tailwind
db/         Scripts SQL (esquema y datos de prueba)
docs/       Contrato de API, convenciones del equipo, diagramas
```

## Requisitos

- JDK 21
- Node.js 20 o superior
- PostgreSQL 16

## Cómo ejecutarlo en local

### 1. Base de datos

```bash
createdb -U postgres capital_humano
psql -U postgres -d capital_humano -f db/esquema.sql   # tablas
psql -U postgres -d capital_humano -f db/datos.sql     # datos de prueba
```

Detalle y usuarios/candidatos de prueba en [`db/README.md`](db/README.md). Alternativa: con la base vacía, al iniciar el backend
Hibernate crea las tablas (`ddl-auto=update`) y `DataLoader` carga el mismo set de datos (no combinar los dos caminos sobre la misma base).
La conexión se configura con variables de entorno (valores por defecto entre paréntesis):

| Variable | Descripción |
|---|---|
| `DB_URL` | (`jdbc:postgresql://localhost:5432/capital_humano`) |
| `DB_USER` | (`postgres`) |
| `DB_PASSWORD` | (`1234`) |

### 2. Backend (puerto 8080)

```bash
cd api
./mvnw spring-boot:run
```

### 3. Frontend (puerto 3000)

```bash
cd frontend
npm install
npm run dev
```

El navegador solo habla con `http://localhost:3000`: Next.js reenvía `/api/*` al backend, por lo que no hace falta CORS
y la cookie de sesión viaja sola. Si el backend no está en `http://localhost:8080`, definir `API_URL` **al iniciar `npm run dev`
o al hacer `npm run build`** (Next resuelve el proxy en ese momento):

```bash
API_URL=http://otro-host:8080 npm run dev
```

## Prueba punta a punta

El recorrido completo, caso de uso por caso de uso y con los datos de `db/datos.sql`, está en [`docs/guion-prueba-e2e.md`](docs/guion-prueba-e2e.md).

## Tests

El workflow `.github/workflows/ci.yml` corre estos mismos tests (con un PostgreSQL de servicio), el lint y el build del frontend en cada push y pull request.

```bash
cd api
./mvnw test
```

Los tests de gestores y controladores usan Mockito y no necesitan base. `ImplTpApplicationTests` levanta el contexto completo de Spring y **sí necesita PostgreSQL** accesible (paso 1) con la base creada.

El informe de cobertura (JaCoCo) queda en `api/target/site/jacoco/index.html`. Los gestores con más tests son `GestorPreguntas`, `GestorEvaluacion`,
`GestorCuestionarios` y `GestorOrdenMerito`.

## Patrones de diseño

| Patrón | Dónde | Para qué |
|---|---|---|
| **Builder** (creacional) | `servicios/OpcionDeRespuestaBuilder`, usado por `GestorOpcionesRespuesta.darAltaOpcion` (CU029) | Arma una opción de respuesta válida: normaliza a mayúsculas y valida los campos obligatorios antes de instanciar. |
| **Strategy** (comportamiento) | `servicios/ParserImportacionCandidatos` y su implementación `ParserCsvCandidatos`, usados por `GestorCandidatos.importarCandidatos` (CU006) | El formato del archivo de candidatos es intercambiable: otro formato es otra estrategia, sin tocar el gestor. |
| **Adapter** (estructural) | `servicios/AdaptadorServicioAutenticacionLDAP` adapta `DirectorioLdap` (DN y códigos de resultado LDAP) al contrato `ServicioAutenticacionLDAP` que usa `GestorAutenticacion` (CU001) | Si el directorio simulado (`DirectorioLdapSimulado`) se reemplaza por uno real, el gestor no cambia. |
| **Observer** (comportamiento) | `gestores/observer/`: `GestorPreguntas` es el *observable* (extiende `ObservablePregunta`) y `AuditoriaPreguntaObserver` el *observador* (CU021, CU022, CU023) | Cada alta, modificación o baja de una pregunta se notifica a sus observadores; el de auditoría registra la operación con el usuario de la sesión sin que el gestor conozca la auditoría. |

El acceso a datos se hace con el patrón **DAO** que pide el enunciado (interfaces en `dao/`, implementadas por Spring Data JPA); se cuenta como requisito de arquitectura, no como uno de los cuatro patrones anteriores. Los gestores, DAO y servicios son beans de Spring, es decir, instancias únicas gestionadas por el contenedor, pero eso no se cuenta como patrón propio.

## Endpoints (API REST)

La API usa **sesión por cookie**. Todo `/api/**` exige un consultor autenticado salvo `/api/auth/**` y `/api/salud`;
un endpoint puede cambiarlo con `@RequiereRol`. Los errores siempre tienen el formato `ApiError`
(`status`, `error`, `mensaje`, `path`, `detalles`).

| Método | Ruta | CU | Descripción | Estado |
|---|---|---|---|---|
| GET | `/api/salud` | – | Comprueba que la API responde | listo |
| GET | `/api/auth/sesion` | 001 | Perfil de la sesión actual | listo |
| POST | `/api/auth/logout` | 001 | Cierra la sesión (botón Salir) | listo |
| POST | `/api/auth/consultor` | 001 | Login del consultor (LDAP) | listo |
| POST | `/api/auth/candidato` | 001 | Login del candidato (documento + clave) | listo |
| POST | `/api/candidatos/importar` | 006 | Importa candidatos desde un CSV (multipart, parte `archivo`) | listo |
| GET | `/api/puestos` | 009 | Lista los puestos activos con sus competencias | listo |
| POST | `/api/puestos` | 009 | Alta de puesto con competencias y ponderaciones (crea la empresa si no existe) | listo |
| GET | `/api/opciones-respuesta?nombre=` | 024 | Busca opciones de respuesta ("contiene"; sin nombre devuelve todas) | listo |
| POST | `/api/opciones-respuesta` | 029 | Alta de opción de respuesta | listo |
| GET | `/api/competencias` | 013 | Lista competencias activas | listo |
| POST | `/api/competencias` | 013 | Alta de competencia | listo |
| GET | `/api/factores?idCompetencia=` | 017 | Lista factores activos | listo |
| POST | `/api/factores` | 017 | Alta de factor | listo |
| GET | `/api/preguntas?competencia=&factor=&nombre=` | 020 | Busca preguntas ("contiene"; sin criterios devuelve todas las activas) | listo |
| GET | `/api/preguntas/{id}` | 022 | Pregunta activa con sus opciones de respuesta ordenadas | listo |
| POST | `/api/preguntas` | 021 | Alta de pregunta con opciones ponderadas (suma 10; con auditoría) | listo |
| PUT | `/api/preguntas/{id}` | 022 | Modifica una pregunta (competencia y factor no cambian; con auditoría) | listo |
| DELETE | `/api/preguntas/{id}` | 023 | Baja lógica de una pregunta (con auditoría) | listo |
| GET | `/api/candidatos?apellido=&nombre=&nroCandidato=` | 025 | Busca candidatos para evaluar | listo |
| POST | `/api/evaluaciones/validar-candidatos` | 025 | Valida los candidatos elegidos (409 si tienen cuestionario activo o en proceso) | listo |
| GET | `/api/evaluaciones/puestos` | 025 | Puestos con su empresa | listo |
| GET | `/api/evaluaciones/puestos/{id}/competencias` | 025 | Competencias del puesto y ponderación requerida | listo |
| POST | `/api/evaluaciones/claves` | 025 | Genera las claves de ingreso (no guarda) | listo |
| POST | `/api/evaluaciones` | 025 | Guarda la evaluación y crea los cuestionarios ACTIVOS | listo |
| POST | `/api/evaluaciones/{id}/exportar` | 025 | Descarga el Excel con candidatos y claves | listo |
| GET | `/api/cuestionario` | 026 | Instrucciones y estado del cuestionario del candidato | listo |
| POST | `/api/cuestionario/iniciar` | 026 | Inicia el cuestionario y devuelve el primer bloque | listo |
| GET | `/api/cuestionario/bloque` | 026 | Bloque pendiente (para retomar) | listo |
| POST | `/api/cuestionario/bloque` | 026 | Guarda las respuestas de un bloque | listo |
| GET | `/api/orden-merito/puestos?codigo=&puesto=&empresa=` | 028 | Busca puestos con candidatos y evaluaciones | listo |
| GET | `/api/orden-merito/puestos/{id}/evaluaciones` | 028 | Evaluaciones del puesto | listo |
| POST | `/api/orden-merito/puestos/{id}` | 028 | Emite el orden de mérito (lista vacía = todas las evaluaciones) | listo |

Están implementados todos los casos de uso obligatorios del enunciado. El CU033 (opcional) no se implementó.

Ejemplos (el usuario de prueba es `CONSULTOR` / `1234`; los datos salen de `db/datos.sql`):

```bash
curl -i http://localhost:8080/api/salud
curl -i -c cookies.txt -X POST http://localhost:8080/api/auth/consultor \
  -H "Content-Type: application/json" -d '{"usuario":"consultor","contrasenia":"1234"}'
curl -i -b cookies.txt http://localhost:8080/api/auth/sesion

# CU006 – importar candidatos
curl -b cookies.txt -F "archivo=@db/candidatos-ejemplo.csv" http://localhost:8080/api/candidatos/importar

# CU009 – alta de puesto (las competencias salen de GET /api/competencias) / listado
curl -b cookies.txt -X POST http://localhost:8080/api/puestos -H "Content-Type: application/json" \
  -d '{"codigo":"C900","nombrePuesto":"Analista Funcional","descripcion":"Relevamiento y especificación","empresa":"TechSolutions S.A.","competencias":[{"idCompetencia":1,"ponderacionRequerida":8}]}'
curl -b cookies.txt http://localhost:8080/api/puestos

# CU024 – buscar opciones de respuesta / CU029 – alta
curl -b cookies.txt "http://localhost:8080/api/opciones-respuesta?nombre=de"
curl -b cookies.txt -X POST http://localhost:8080/api/opciones-respuesta -H "Content-Type: application/json" \
  -d '{"nombre":"Frecuencia","descripcion":"Nunca, a veces, siempre"}'

# CU020 – buscar preguntas / CU023 – dar de baja
curl -b cookies.txt "http://localhost:8080/api/preguntas?competencia=equipo"

# CU021 – alta de pregunta (los ids de opciones salen de GET /api/opciones-respuesta; las ponderaciones suman 10)
curl -b cookies.txt -X POST http://localhost:8080/api/preguntas -H "Content-Type: application/json" \
  -d '{"idFactor":1,"nombre":"Priorización","enunciado":"¿Cómo prioriza sus tareas?","descripcion":"",
       "respuestas":[{"orden":1,"idOpcionRespuesta":1,"ponderacion":6},{"orden":2,"idOpcionRespuesta":2,"ponderacion":4}]}'

# CU022 – ver y modificar la pregunta 1 (409 si se quita una opción que ya fue respondida)
curl -b cookies.txt http://localhost:8080/api/preguntas/1
curl -b cookies.txt -X PUT http://localhost:8080/api/preguntas/1 -H "Content-Type: application/json" \
  -d '{"nombre":"Nuevo nombre","enunciado":"¿Nuevo enunciado?","descripcion":"",
       "respuestas":[{"orden":1,"idOpcionRespuesta":1,"ponderacion":10}]}'

# CU028 – orden de mérito del puesto 1 (todas sus evaluaciones)
curl -b cookies.txt "http://localhost:8080/api/orden-merito/puestos?codigo=C001"
curl -b cookies.txt -X POST http://localhost:8080/api/orden-merito/puestos/1

# CU025 – evaluar candidatos: validar, ver competencias, generar claves, guardar y exportar
curl -b cookies.txt -X POST http://localhost:8080/api/evaluaciones/validar-candidatos \
  -H "Content-Type: application/json" -d '{"nrosCandidato":["013","014"]}'
curl -b cookies.txt http://localhost:8080/api/evaluaciones/puestos/1/competencias
curl -b cookies.txt -X POST http://localhost:8080/api/evaluaciones/claves \
  -H "Content-Type: application/json" -d '{"idPuesto":1,"nrosCandidato":["013","014"]}'
# guardar con las claves devueltas por el paso anterior:
curl -b cookies.txt -X POST http://localhost:8080/api/evaluaciones \
  -H "Content-Type: application/json" \
  -d '{"idPuesto":1,"candidatos":[{"nroCandidato":"013","claveIngreso":"AB12CD34"},{"nroCandidato":"014","claveIngreso":"EF56GH78"}]}'
curl -b cookies.txt -X POST -OJ http://localhost:8080/api/evaluaciones/5/exportar

# CU001 candidato + CU026 – completar cuestionario (cookie aparte)
curl -c cand.txt -X POST http://localhost:8080/api/auth/candidato \
  -H "Content-Type: application/json" -d '{"tipoDocumento":"DNI","nroDocumento":"18444555","clave":"kVjawIss"}'
curl -b cand.txt -X POST http://localhost:8080/api/cuestionario/iniciar
curl -b cand.txt http://localhost:8080/api/cuestionario/bloque
```

Detalle de cada endpoint: [`docs/contrato-api.md`](docs/contrato-api.md) y los `docs/api-cu0*.md`. Convenciones de trabajo: [`docs/convenciones.md`](docs/convenciones.md).
