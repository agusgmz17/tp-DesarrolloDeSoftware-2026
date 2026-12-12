# Frontend – Capit@l Humano

Aplicación Next.js 16 (App Router, React 19, TypeScript, Tailwind). Habla solo con el mismo origen: Next.js reenvía `/api/*` al backend Spring Boot (puerto 8080), así que no hace falta CORS y la cookie de sesión viaja sola.

```bash
npm install
npm run dev        # http://localhost:3000
npm run lint
npm run build      # build de producción
```

Si el backend no corre en `http://localhost:8080`, definir `API_URL` al iniciar `npm run dev` o `npm run build` (Next resuelve el proxy en ese momento):

```bash
API_URL=http://otro-host:8080 npm run dev
```

Estructura: `app/(consultor)` y `app/(candidato)` (rutas protegidas por perfil), `app/*/login`, `components/` (Alerta, Cargando, Dialogo, BarraSuperior, RutaProtegida), `lib/` (cliente HTTP y un módulo por caso de uso; `lib/menu.ts` define el menú del consultor) y `context/AuthContext.tsx`.

Instrucciones completas (base de datos, backend, endpoints, tests): [`README.md`](../README.md) de la raíz.
