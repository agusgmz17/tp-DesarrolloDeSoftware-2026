/** Perfil con el que se autenticó la persona (CU001). */
export type Rol = "CONSULTOR" | "CANDIDATO";

/** Respuesta de GET /api/auth/sesion (ver SesionDTO.java). */
export type Sesion = {
  autenticado: boolean;
  rol: Rol | null;
  usuario: string | null;
};

export const SESION_ANONIMA: Sesion = { autenticado: false, rol: null, usuario: null };

/** Respuesta de POST /api/candidatos/importar (ver ResultadoImportacionDTO.java). */
export type ResultadoImportacion = { creados: number; actualizados: number; eliminados: number };
