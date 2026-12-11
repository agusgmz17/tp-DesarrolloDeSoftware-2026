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
```

El esquema lo crea Hibernate al iniciar el backend (`ddl-auto=update`) y `DataLoader` carga los datos de prueba
(incluye el usuario `consultor`). La conexión se configura con variables de entorno (valores por defecto entre paréntesis):

| Variable | Descripción |
|---|---|
| `DB_URL` | (`jdbc:postgresql://localhost:5432/capital_humano`) |
| `DB_USER` | (`postgres`) |
| `DB_PASSWORD` | (`1234`) |

> Pendiente: script SQL de esquema y datos en `db/` (requisito de la entrega).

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

## Tests

```bash
cd api
./mvnw test
```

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
| POST | `/api/candidatos/importar` | 006 | Importa candidatos desde un CSV | pendiente |
| GET | `/api/preguntas?competencia=&factor=&nombre=` | 020 | Busca preguntas ("contiene"; al menos un criterio) | listo |
| DELETE | `/api/preguntas/{id}` | 023 | Baja lógica de una pregunta (con auditoría) | listo |

Ejemplo (el usuario de prueba es `CONSULTOR` / `1234`):

```bash
curl -i http://localhost:8080/api/salud
curl -i -c cookies.txt -X POST http://localhost:8080/api/auth/consultor \
  -H "Content-Type: application/json" -d '{"usuario":"consultor","contrasenia":"1234"}'
curl -i -b cookies.txt http://localhost:8080/api/auth/sesion
```

Detalle de cada endpoint pendiente: [`docs/contrato-api.md`](docs/contrato-api.md). Convenciones de trabajo: [`docs/convenciones.md`](docs/convenciones.md).
