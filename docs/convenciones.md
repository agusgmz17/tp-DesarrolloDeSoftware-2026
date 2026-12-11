# Convenciones del equipo

## Ramas (feature branch)
- `main`: siempre ejecutable. `develop`: integración.
- Una rama por tarea, salida de `develop`: `feature/cu001-login-consultor`, `feature/cu006-importar-candidatos`, `fix/...`.
- Se integra con pull request (el otro integrante revisa).

## Commits (Conventional Commits)
`tipo(alcance): descripción en minúscula`, por ejemplo:
- `feat(auth): agregar login de consultor`
- `feat(candidatos): importar candidatos desde csv`
- `test(auth): cubrir GestorAutenticacion`
- `docs: actualizar contrato de api`

Tipos: `feat`, `fix`, `test`, `docs`, `refactor`, `chore`.

## Código
- Lógica de negocio solo en gestores; los controladores REST solo traducen HTTP ↔ gestor.
- Acceso a datos solo por DAO.
- Mensajes de excepción redactados para el usuario final (el front los muestra tal cual).
- Javadoc en clases y métodos públicos nuevos.
- Cada gestor nuevo con tests unitarios (JUnit + Mockito); el objetivo es ≥ 80 % de cobertura en 3 clases de servicio.
