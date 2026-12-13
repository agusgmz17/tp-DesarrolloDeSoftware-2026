import { api, descargar } from "./api";

/** CandidatoDTO (solo los campos que usa la pantalla). */
export type CandidatoBusqueda = {
  nroCandidato: string;
  apellido: string;
  nombre: string;
  tipoDocumento: string;
  nroDocumento: string;
};

export type FiltrosCandidato = { apellido: string; nombre: string; nroCandidato: string };

/** PuestoDTO. */
export type PuestoEvaluable = {
  id: number;
  codigo: string;
  nombrePuesto: string;
  empresa: string;
};

/** PuestoCompetenciaDTO. */
export type CompetenciaPuesto = {
  idCompetencia: number;
  nombreCompetencia: string;
  ponderacionRequerida: number | null;
};

/** CandidatoClaveDTO. */
export type CandidatoConClave = CandidatoBusqueda & { claveIngreso: string };

export type EvaluacionGenerada = { idEvaluacion: number; candidatos: CandidatoConClave[] };

/** CU025, paso 3. */
export function buscarCandidatos(filtros: FiltrosCandidato): Promise<CandidatoBusqueda[]> {
  const params = new URLSearchParams();
  (Object.entries(filtros) as [string, string][]).forEach(([k, v]) => {
    if (v.trim()) params.set(k, v.trim());
  });
  return api.get<CandidatoBusqueda[]>(`/api/candidatos?${params.toString()}`);
}

/** Pasos 4.A y 6: 409 si algún candidato tiene un cuestionario activo o en proceso. */
export function validarCandidatos(nrosCandidato: string[]): Promise<CandidatoBusqueda[]> {
  return api.post("/api/evaluaciones/validar-candidatos", { idPuesto: null, nrosCandidato });
}

export function listarPuestos(): Promise<PuestoEvaluable[]> {
  return api.get("/api/evaluaciones/puestos");
}

/** Pasos 9 y 9.A: 409 con las competencias que no pueden evaluarse. */
export function competenciasDelPuesto(idPuesto: number): Promise<CompetenciaPuesto[]> {
  return api.get(`/api/evaluaciones/puestos/${idPuesto}/competencias`);
}

/** Paso 11: claves generadas (todavía no se guardó nada). */
export function generarClaves(idPuesto: number, nrosCandidato: string[]): Promise<CandidatoConClave[]> {
  return api.post("/api/evaluaciones/claves", { idPuesto, nrosCandidato });
}

/** Pasos 12-13. */
export function finalizarEvaluacion(idPuesto: number, claves: CandidatoConClave[]): Promise<EvaluacionGenerada> {
  return api.post("/api/evaluaciones", {
    idPuesto,
    candidatos: claves.map((c) => ({ nroCandidato: c.nroCandidato, claveIngreso: c.claveIngreso })),
  });
}

type SelectorArchivo = {
  showSaveFilePicker?: (opciones: { suggestedName: string }) => Promise<{
    createWritable: () => Promise<{ write: (datos: Blob) => Promise<void>; close: () => Promise<void> }>;
  }>;
};

/**
 * Pasos 14-17: baja el Excel y deja elegir la carpeta (selector de archivos del navegador cuando
 * existe; si no, descarga directa).
 *
 * @returns `true` si se guardó, `false` si el usuario canceló el selector (flujo 16.A)
 */
export async function exportarExcel(idEvaluacion: number): Promise<boolean> {
  const { blob, nombre } = await descargar(`/api/evaluaciones/${idEvaluacion}/exportar`, { method: "POST" });
  const nombreArchivo = nombre ?? "candidatos-claves.xls";

  const selector = (window as unknown as SelectorArchivo).showSaveFilePicker;
  if (selector) {
    try {
      const archivo = await selector.call(window, { suggestedName: nombreArchivo });
      const escritura = await archivo.createWritable();
      await escritura.write(blob);
      await escritura.close();
      return true;
    } catch (err) {
      if (err instanceof DOMException && err.name === "AbortError") return false;
      // Cualquier otro problema del selector (permisos, activación): se cae a la descarga normal.
    }
  }

  const url = URL.createObjectURL(blob);
  const enlace = document.createElement("a");
  enlace.href = url;
  enlace.download = nombreArchivo;
  document.body.appendChild(enlace);
  enlace.click();
  enlace.remove();
  URL.revokeObjectURL(url);
  return true;
}
