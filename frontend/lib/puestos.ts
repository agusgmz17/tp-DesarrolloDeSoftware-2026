import { api } from "./api";

/** Competencia y ponderación requerida para un puesto (ver PuestoCompetenciaDTO.java). */
export type PuestoCompetencia = {
    idCompetencia: number;
    nombreCompetencia?: string;
    ponderacionRequerida: number;
};

/** Puesto tal como lo devuelve la API (ver PuestoDTO.java). */
export type Puesto = {
    id: number;
    codigo: string;
    nombrePuesto: string;
    descripcion: string;
    empresa: string;
    competencias: PuestoCompetencia[];
};

export type NuevoPuesto = {
    codigo: string;
    nombrePuesto: string;
    descripcion: string;
    empresa: string;
    competencias: PuestoCompetencia[];
};

/** Lista todos los puestos activos. */
export function listarPuestos(): Promise<Puesto[]> {
    return api.get<Puesto[]>("/api/puestos");
}

/** CU009: da de alta un nuevo puesto o función. */
export function crearPuesto(datos: NuevoPuesto): Promise<Puesto> {
    return api.post<Puesto>("/api/puestos", datos);
}