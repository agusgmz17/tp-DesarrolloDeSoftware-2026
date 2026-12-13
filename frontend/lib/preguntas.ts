import { api } from "./api";

/** Ítem de respuesta asociado a una pregunta (ver ItemRespuestaDTO.java). */
export type ItemRespuesta = {
  id?: number;
  idOpcionRespuesta: number;
  orden: number;
  descripcion?: string;
  ponderacion: number;
};

/** Pregunta tal como la devuelve la API (ver PreguntaDTO.java). */
export type Pregunta = {
  id: number;
  nombre: string;
  enunciado: string | null;
  descripcion: string | null;
  idFactor: number | null;
  nombreFactor: string | null;
  nombreCompetencia: string | null;
  respuestas?: ItemRespuesta[];
};

export type NuevaPregunta = {
  idFactor: number;
  nombre: string;
  enunciado: string;
  descripcion?: string;
  respuestas: {
    idOpcionRespuesta: number;
    orden: number;
    ponderacion: number;
  }[];
};

export type ModificarPregunta = {
  nombre: string;
  enunciado: string;
  descripcion?: string;
  respuestas: {
    idOpcionRespuesta: number;
    orden: number;
    ponderacion: number;
  }[];
};

export type CriteriosPregunta = {
  competencia: string;
  factor: string;
  nombre: string;
};

/** Respuesta de DELETE /api/preguntas/{id} (ver BajaPreguntaDTO.java). */
export type BajaPregunta = {
  nombre: string;
  mensaje: string;
};

/** CU020: busca preguntas cuyos competencia/factor/nombre CONTIENEN el texto indicado. */
export function buscarPreguntas(criterios: CriteriosPregunta): Promise<Pregunta[]> {
  const params = new URLSearchParams();
  (Object.entries(criterios) as [string, string][]).forEach(([clave, valor]) => {
    if (valor.trim()) params.set(clave, valor.trim());
  });
  const query = params.toString();
  return api.get<Pregunta[]>(query ? `/api/preguntas?${query}` : "/api/preguntas");
}

/** CU022 (Paso 1): obtiene una pregunta activa por ID con sus opciones de respuesta. */
export function obtenerPregunta(id: number): Promise<Pregunta> {
  return api.get<Pregunta>(`/api/preguntas/${id}`);
}

/** CU021: da de alta una nueva pregunta con sus opciones de respuesta ponderadas. */
export function crearPregunta(datos: NuevaPregunta): Promise<Pregunta> {
  return api.post<Pregunta>("/api/preguntas", datos);
}

/** CU022: modifica los datos de una pregunta existente. */
export function modificarPregunta(id: number, datos: ModificarPregunta): Promise<Pregunta> {
  return api.put<Pregunta>(`/api/preguntas/${id}`, datos);
}

/** CU023: baja lógica de una pregunta. */
export function eliminarPregunta(id: number): Promise<BajaPregunta> {
  return api.delete<BajaPregunta>(`/api/preguntas/${id}`);
}