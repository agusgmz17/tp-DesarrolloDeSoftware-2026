import { api } from "./api";

/** Opción de respuesta de una pregunta (ver ItemRespuestaDTO.java). La ponderación nunca llega al candidato. */
export type ItemRespuesta = {
  id: number;
  orden: number | null;
  descripcion: string;
};

export type PreguntaCuestionario = {
  id: number;
  nombre: string;
  enunciado: string;
  descripcion: string | null;
  respuestas: ItemRespuesta[];
};

export type EstadoCuestionario = "ACTIVO" | "EN_PROCESO" | "INCOMPLETO" | "SIN_CONTESTAR" | "COMPLETO";

/** Respuesta de /api/cuestionario* (ver CuestionarioDTO.java). `preguntas` solo viene en los bloques. */
export type Cuestionario = {
  idCuestionario: number;
  nombrePuesto: string;
  estado: EstadoCuestionario;
  cantidadPreguntas: number | null;
  bloqueActual: number | null;
  totalBloques: number | null;
  preguntas: PreguntaCuestionario[] | null;
};

/** Respuesta de POST /api/cuestionario/bloque (ver ResultadoBloqueDTO.java). */
export type ResultadoBloque = {
  finalizado: boolean;
  mensaje: string | null;
  siguiente: Cuestionario | null;
};

/** CU026 paso 1: datos para la pantalla de instrucciones (o para retomar si ya está EN_PROCESO). */
export const obtenerCuestionario = () => api.get<Cuestionario>("/api/cuestionario");

/** CU026 pasos 2-3: acepta las instrucciones; devuelve el primer bloque. */
export const iniciarCuestionario = () => api.post<Cuestionario>("/api/cuestionario/iniciar");

/** CU026 FA 1.C: bloque pendiente de un cuestionario ya iniciado. */
export const obtenerBloqueActual = () => api.get<Cuestionario>("/api/cuestionario/bloque");

/** CU026 pasos 5-8: envía las respuestas del bloque (idPregunta -> idItem). */
export const guardarBloque = (numeroBloque: number, respuestas: Record<number, number>) =>
  api.post<ResultadoBloque>("/api/cuestionario/bloque", { numeroBloque, respuestas });
