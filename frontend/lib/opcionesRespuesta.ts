import { api } from "./api";

/** Opción de respuesta tal como la devuelve la API (ver OpcionDeRespuestaDTO.java). */
export type OpcionDeRespuesta = {
    id: number;
    nombre: string;
    descripcion: string;
};

export type NuevaOpcionDeRespuesta = {
    nombre: string;
    descripcion: string;
};

/** CU024: busca opciones de respuesta activas (si `nombre` está vacío, devuelve todas). */
export function buscarOpcionesRespuesta(nombre = ""): Promise<OpcionDeRespuesta[]> {
    const query = nombre.trim() ? `?nombre=${encodeURIComponent(nombre.trim())}` : "";
    return api.get<OpcionDeRespuesta[]>(`/api/opciones-respuesta${query}`);
}

/** CU029: da de alta una nueva opción de respuesta. */
export function crearOpcionRespuesta(datos: NuevaOpcionDeRespuesta): Promise<OpcionDeRespuesta> {
    return api.post<OpcionDeRespuesta>("/api/opciones-respuesta", datos);
}