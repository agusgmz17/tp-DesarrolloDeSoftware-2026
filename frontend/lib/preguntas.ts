import { api } from "./api";

/** Pregunta tal como la devuelve GET /api/preguntas (ver PreguntaDTO.java). */
export type Pregunta = {
  id: number;
  nombre: string;
  enunciado: string | null;
  descripcion: string | null;
  idFactor: number | null;
  nombreFactor: string | null;
  nombreCompetencia: string | null;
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

/** CU023: baja lógica de una pregunta. */
export function eliminarPregunta(id: number): Promise<BajaPregunta> {
  return api.delete<BajaPregunta>(`/api/preguntas/${id}`);
}
