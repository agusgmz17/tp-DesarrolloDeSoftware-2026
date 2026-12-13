import { api } from "./api";

/** Competencia tal como la devuelve la API (ver CompetenciaDTO.java). */
export type Competencia = {
    id: number;
    codigo: string;
    nombre: string;
    descripcion: string;
};

export type NuevaCompetencia = {
    codigo: string;
    nombre: string;
    descripcion: string;
};

/** Lista todas las competencias activas. */
export function listarCompetencias(): Promise<Competencia[]> {
    return api.get<Competencia[]>("/api/competencias");
}

/** CU013: da de alta una nueva competencia. */
export function crearCompetencia(datos: NuevaCompetencia): Promise<Competencia> {
    return api.post<Competencia>("/api/competencias", datos);
}