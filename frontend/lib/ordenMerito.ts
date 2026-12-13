import { api } from "./api";

/** PuestoDTO tal como lo devuelve GET /api/orden-merito/puestos. */
export type PuestoMerito = {
  id: number;
  codigo: string;
  nombrePuesto: string;
  empresa: string;
  cantidadCandidatos: number;
  evaluacionesCompletas: number;
};

export type CriteriosPuesto = { codigo: string; puesto: string; empresa: string };

/** EvaluacionResumenDTO. */
export type EvaluacionResumen = {
  id: number;
  fechaCreacion: string | null;
  cantidadCandidatos: number;
  cuestionariosCompletos: number;
  completa: boolean;
};

/** CandidatoMeritoDTO. `puntajeObtenido` solo viene si el cuestionario está COMPLETO. */
export type CandidatoMerito = {
  tipoDocumento: string | null;
  nroDocumento: string | null;
  apellido: string | null;
  nombre: string | null;
  puntajeObtenido: number | null;
  estadoCuestionario: string;
  fechaInicio: string | null;
  fechaFin: string | null;
  fechaUltimoCambioEstado: string | null;
  cantidadAccesos: number | null;
  competenciasNoAlcanzadas: string[];
};

export type ReporteOrdenMerito = {
  puesto: { id: number; codigo: string; nombrePuesto: string; empresa: string };
  evaluaciones: number[];
  fechaEmision: string;
  aprobados: CandidatoMerito[];
  noAlcanzaron: CandidatoMerito[];
  restoPorEstado: { estado: string; candidatos: CandidatoMerito[] }[];
};

/** Código visible de una evaluación (E001, E012…). */
export function codigoEvaluacion(id: number): string {
  return `E${String(id).padStart(3, "0")}`;
}

export function buscarPuestos(c: CriteriosPuesto): Promise<PuestoMerito[]> {
  const params = new URLSearchParams();
  (Object.entries(c) as [string, string][]).forEach(([k, v]) => {
    if (v.trim()) params.set(k, v.trim());
  });
  return api.get<PuestoMerito[]>(`/api/orden-merito/puestos?${params.toString()}`);
}

export function listarEvaluaciones(idPuesto: number): Promise<EvaluacionResumen[]> {
  return api.get<EvaluacionResumen[]>(`/api/orden-merito/puestos/${idPuesto}/evaluaciones`);
}

/** `ids` vacío = TODAS las evaluaciones del puesto. */
export function emitirOrdenMerito(idPuesto: number, ids: number[]): Promise<ReporteOrdenMerito> {
  return api.post<ReporteOrdenMerito>(`/api/orden-merito/puestos/${idPuesto}`, { idsEvaluaciones: ids });
}
