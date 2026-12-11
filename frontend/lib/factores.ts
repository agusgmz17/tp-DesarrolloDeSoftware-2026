import { api } from "./api";

/** Factor tal como lo devuelve la API (ver FactorDTO.java). */
export type Factor = {
    id: number;
    codigo: string;
    nombre: string;
    descripcion: string;
    nroOrden: number;
    idCompetencia: number;
    nombreCompetencia: string;
};

export type NuevoFactor = {
    codigo: string;
    nombre: string;
    descripcion: string;
    nroOrden: number;
    idCompetencia: number;
};

/** Lista factores activos, opcionalmente filtrados por competencia. */
export function listarFactores(idCompetencia?: number): Promise<Factor[]> {
    const query = idCompetencia ? `?idCompetencia=${idCompetencia}` : "";
    return api.get<Factor[]>(`/api/factores${query}`);
}

/** CU017: da de alta un nuevo factor. */
export function crearFactor(datos: NuevoFactor): Promise<Factor> {
    return api.post<Factor>("/api/factores", datos);
}