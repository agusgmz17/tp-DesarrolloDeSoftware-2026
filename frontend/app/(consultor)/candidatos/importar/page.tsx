"use client";

import { useEffect, useRef, useState, type ChangeEvent } from "react";
import { usePathname, useRouter } from "next/navigation";
import Alerta from "@/components/Alerta";
import Cargando from "@/components/Cargando";
import { api, ApiError } from "@/lib/api";
import type { ResultadoImportacion } from "@/lib/types";

/** Mismo límite que `spring.servlet.multipart.max-file-size` en el backend. */
const TAMANIO_MAXIMO_BYTES = 10 * 1024 * 1024;

type Fase =
  | { nombre: "seleccion" }
  | { nombre: "importando" }
  | { nombre: "exito"; resultado: ResultadoImportacion };

type ErrorVisible = { mensaje: string; detalles: string[] };

/** CU006 – Importar candidatos desde un archivo CSV. */
export default function ImportarCandidatos() {
  const router = useRouter();
  const pathname = usePathname();
  const inputArchivoRef = useRef<HTMLInputElement | null>(null);

  const [archivo, setArchivo] = useState<File | null>(null);
  const [fase, setFase] = useState<Fase>({ nombre: "seleccion" });
  const [error, setError] = useState<ErrorVisible | null>(null);

  function resetearEstado() {
   setArchivo(null);
   setError(null);
   setFase({ nombre: "seleccion" });
   if (inputArchivoRef.current) {
     inputArchivoRef.current.value = "";
   }
  }

  useEffect(() => {
   resetearEstado();
  }, [pathname]);

  function volverAlMenu() {
    resetearEstado();
   router.push("/menu");
  }

  function elegirArchivo(evento: ChangeEvent<HTMLInputElement>) {
    const elegido = evento.target.files?.[0] ?? null;
    setError(null);
    setArchivo(null);

    if (!elegido) return;
    if (!elegido.name.toLowerCase().endsWith(".csv")) {
      evento.target.value = "";
      setError({ mensaje: "El archivo debe tener formato CSV (.csv).", detalles: [] });
      return;
    }
    if (elegido.size > TAMANIO_MAXIMO_BYTES) {
      evento.target.value = "";
      setError({ mensaje: "El archivo supera el tamaño máximo permitido (10 MB).", detalles: [] });
      return;
    }
    setArchivo(elegido);
  }

  async function importar() {
    if (!archivo) return;
    setError(null);
    setFase({ nombre: "importando" });

    const datos = new FormData();
    datos.append("archivo", archivo);

    try {
      const resultado = await api.upload<ResultadoImportacion>("/api/candidatos/importar", datos);
      setFase({ nombre: "exito", resultado });
    } catch (e) {
      const apiError = e instanceof ApiError ? e : null;
      setError({
        mensaje: apiError?.message ?? "Ocurrió un error inesperado. Intente nuevamente.",
        detalles: apiError?.detalles ?? [],
      });
      setFase({ nombre: "seleccion" });
    }
  }

  return (
    <div className="max-w-2xl">
      <h1 className="mb-2 text-2xl font-medium">Importar candidatos</h1>
      <p className="mb-6 text-sm text-slate-600">
        Seleccione el archivo CSV (separado por punto y coma) exportado desde el sistema de gestión de candidatos y CV.
      </p>

      {fase.nombre === "importando" && <Cargando texto="Importando candidatos… no cierre esta pantalla." />}

      {fase.nombre === "exito" && (
        <div className="space-y-4">
          <Alerta tipo="exito">La importación finalizó correctamente.</Alerta>
          <dl className="grid grid-cols-3 gap-3 text-center">
            <Estadistica titulo="Creados" valor={fase.resultado.creados} />
            <Estadistica titulo="Actualizados" valor={fase.resultado.actualizados} />
            <Estadistica titulo="Eliminados" valor={fase.resultado.eliminados} />
          </dl>
          <button
            type="button"
            onClick={volverAlMenu}
            className="rounded-lg bg-brand px-4 py-2 text-sm font-medium text-white hover:bg-brand-dark"
          >
            Aceptar
          </button>
        </div>
      )}

      {fase.nombre === "seleccion" && (
        <div className="space-y-4">
          {error && (
            <Alerta tipo="error" detalles={error.detalles}>
              {error.mensaje}
            </Alerta>
          )}

          <div>
            <label htmlFor="archivo" className="mb-1 block text-sm font-medium">
              Archivo de candidatos (.csv)
            </label>
            <input
              ref={inputArchivoRef}
              id="archivo"
              type="file"
              accept=".csv,text/csv"
              onChange={elegirArchivo}
              className="block w-full rounded-lg border border-slate-300 bg-white p-2 text-sm"
            />
          </div>

          <div className="flex gap-3">
            <button
              type="button"
              onClick={importar}
              disabled={!archivo}
              className="rounded-lg bg-brand px-4 py-2 text-sm font-medium text-white hover:bg-brand-dark disabled:cursor-not-allowed disabled:opacity-50"
            >
              Importar
            </button>
            <button
              type="button"
              onClick={volverAlMenu}
              className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium hover:bg-slate-50"
            >
              Cancelar
            </button>
          </div>
        </div>
      )}
    </div>
  );
}

function Estadistica({ titulo, valor }: { titulo: string; valor: number }) {
  return (
    <div className="rounded-xl border border-slate-300 bg-white p-4">
      <dt className="text-xs font-semibold uppercase text-slate-500">{titulo}</dt>
      <dd className="mt-1 text-2xl font-semibold text-brand-dark">{valor}</dd>
    </div>
  );
}
