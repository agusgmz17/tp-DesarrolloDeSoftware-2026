# Base de datos (PostgreSQL 16)

| Archivo | Contenido |
|---|---|
| `esquema.sql` | Creación de todas las tablas, claves foráneas e índices |
| `datos.sql` | Datos de prueba para recorrer todos los casos de uso (5 empresas, 5 puestos, 15 candidatos, 17 preguntas, 4 evaluaciones y 15 cuestionarios en todos los estados) |
| `candidatos-ejemplo.csv`, `candidatos-bajas.csv`, `candidatos-invalido.csv` | Archivos para probar la importación (CU006) |

## Crear la base con los scripts

Sobre una base **vacía** (ejecutar una sola vez):

```bash
createdb -U postgres capital_humano
psql -U postgres -d capital_humano -f db/esquema.sql
psql -U postgres -d capital_humano -f db/datos.sql
```

Para empezar de cero: `dropdb -U postgres capital_humano` y repetir los tres comandos.

## Alternativa: dejar que el backend cree todo

Con la base vacía, al iniciar el backend Hibernate crea las tablas (`ddl-auto=update`) y `DataLoader` carga el mismo set de datos.
`DataLoader` omite la carga si la tabla `empresa` ya tiene registros, así que **no hace falta** (ni conviene) usar los dos caminos sobre la misma base.

## Notas
- `datos.sql` usa fechas relativas a `NOW()` para que los cuestionarios ACTIVO / EN_PROCESO / SIN_CONTESTAR tengan la antigüedad que se quiere probar; si se ejecuta días después, los ACTIVOS recientes pueden quedar vencidos (15 días).
- Usuario de prueba del consultor: `CONSULTOR` / `1234` (el login valida contra un LDAP simulado). El usuario también se inserta en `datos.sql`.
- Candidatos para probar el login del candidato (`POST /api/auth/candidato`): `DNI 18444555` clave `kVjawIss` (cuestionario ACTIVO, evaluación 1) y `LE 15223344` clave `Test2026` (ACTIVO, evaluación 2). `DNI 40321569` / `RdigVeR1` es un cuestionario COMPLETO (debe rechazarse).
- Para probar **retomar un cuestionario empezado**: `DNI 34124521` clave `XyZ98765` (EN_PROCESO, evaluación 1). Tiene el bloque 1 contestado y el bloque 2 pendiente, así que `GET /api/cuestionario/bloque` devuelve el bloque 2.
- Si se agregan entidades o columnas, actualizar `esquema.sql` y `datos.sql` (o regenerar el esquema con `pg_dump -s capital_humano > db/esquema.sql` desde una base creada por Hibernate).
