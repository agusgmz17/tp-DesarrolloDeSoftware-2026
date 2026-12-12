"use client";

import { useState, type FormEvent } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import Alerta from "@/components/Alerta";
import Cargando from "@/components/Cargando";
import Dialogo from "@/components/Dialogo";
import { ApiError } from "@/lib/api";
import {
  buscarPreguntas,
  eliminarPregunta,
  type CriteriosPregunta,
  type Pregunta,
} from "@/lib/preguntas";

const CRITERIOS_VACIOS: CriteriosPregunta = { competencia: "", factor: "", nombre: "" };
const CLASE_CAMPO =
    "w-full rounded-full border border-slate-300 bg-white px-4 py-2.5 outline-none focus:border-brand focus:ring-2 focus:ring-brand/20";
const CLASE_BOTON =
    "rounded-full px-5 py-2.5 text-sm font-semibold disabled:cursor-not-allowed disabled:opacity-50";

/** CU020 – Gestionar preguntas (búsqueda) con CU021 (Alta), CU022 (Modificar) y CU023 (Baja). */
export default function GestionarPreguntas() {
  const router = useRouter();
  const [criterios, setCriterios] = useState<CriteriosPregunta>(CRITERIOS_VACIOS);
  // Criterios de la última búsqueda ejecutada: con ellos se refresca la grilla tras una baja.
  const [ultimaBusqueda, setUltimaBusqueda] = useState<CriteriosPregunta | null>(null);
  const [resultados, setResultados] = useState<Pregunta[] | null>(null);
  const [seleccionada, setSeleccionada] = useState<Pregunta | null>(null);
  const [cargando, setCargando] = useState(false);
  const [error, setError] = useState<{ mensaje: string; detalles: string[] } | null>(null);
  const [confirmando, setConfirmando] = useState(false);
  const [mensajeBaja, setMensajeBaja] = useState<string | null>(null);

  function mostrarError(err: unknown) {
    const apiError = err instanceof ApiError ? err : null;
    setError({
      mensaje: apiError?.message ?? "Ocurrió un error inesperado. Intente nuevamente.",
      detalles: apiError?.detalles ?? [],
    });
  }

  async function ejecutarBusqueda(c: CriteriosPregunta, limpiarError = true) {
    setCargando(true);
    if (limpiarError) setError(null);
    try {
      const encontradas = await buscarPreguntas(c);
      setUltimaBusqueda(c);
      setResultados(encontradas);
      setSeleccionada(null);
    } catch (err) {
      mostrarError(err);
    } finally {
      setCargando(false);
    }
  }

  function buscar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    const limpios = {
      competencia: criterios.competencia.trim(),
      factor: criterios.factor.trim(),
      nombre: criterios.nombre.trim(),
    };

    void ejecutarBusqueda(limpios);
  }

  /** CU023, paso 3: el usuario confirmó ELIMINAR. */
  async function confirmarBaja() {
    if (!seleccionada) return;
    setConfirmando(false);
    setCargando(true);
    setError(null);
    try {
      const baja = await eliminarPregunta(seleccionada.id);
      setMensajeBaja(baja.mensaje);
    } catch (err) {
      mostrarError(err);
      // Si ya no existe (404) la grilla está desactualizada: se refresca.
      if (err instanceof ApiError && err.status === 404 && ultimaBusqueda) {
        await ejecutarBusqueda(ultimaBusqueda, false); // conserva el mensaje de error
      }
    } finally {
      setCargando(false);
    }
  }

  /** CU023, pasos 4 y 5: el usuario aceptó el cartel; se actualiza la grilla (5.B.2 del CU020). */
  async function aceptarBaja() {
    setMensajeBaja(null);
    if (ultimaBusqueda) await ejecutarBusqueda(ultimaBusqueda);
  }

  return (
      <div>
        <h1 className="mb-6 text-2xl font-medium">Gestionar preguntas</h1>

        <form onSubmit={buscar} noValidate className="mb-6 rounded-2xl border border-slate-300 bg-white p-5 shadow-sm">
          <div className="grid gap-4 sm:grid-cols-3">
            {(
                [
                  ["competencia", "Competencia", "Ingrese competencia"],
                  ["factor", "Factor", "Ingrese factor"],
                  ["nombre", "Nombre de pregunta", "Ingrese pregunta"],
                ] as const
            ).map(([campo, etiqueta, placeholder]) => (
                <div key={campo}>
                  <label htmlFor={campo} className="mb-1.5 block text-sm font-semibold">
                    {etiqueta}
                  </label>
                  <input
                      id={campo}
                      type="text"
                      autoComplete="off"
                      placeholder={placeholder}
                      value={criterios[campo]}
                      onChange={(e) => setCriterios({ ...criterios, [campo]: e.target.value })}
                      className={CLASE_CAMPO}
                  />
                </div>
            ))}
          </div>

          <div className="mt-5 flex flex-wrap justify-end gap-3">
            <Link
                href="/preguntas/nueva"
                className={`${CLASE_BOTON} inline-block border border-slate-400 bg-slate-100 hover:bg-slate-200`}
            >
              ➕ Nuevo
            </Link>
            <button type="submit" disabled={cargando} className={`${CLASE_BOTON} bg-brand-dark text-white hover:bg-indigo-900`}>
              🔍 Buscar
            </button>
          </div>
        </form>

        {error && (
            <div className="mb-4">
              <Alerta tipo="error" detalles={error.detalles}>
                {error.mensaje}
              </Alerta>
            </div>
        )}

        {cargando && <Cargando texto="Procesando…" />}

        {!cargando && resultados && (
            <section aria-label="Resultados de la búsqueda">
              <div className="max-h-96 overflow-auto rounded-2xl border border-slate-300 bg-white shadow-sm">
                <table className="w-full text-left text-sm">
                  <thead className="sticky top-0 z-10 bg-slate-100">
                  <tr>
                    <th scope="col" className="w-24 px-4 py-3">Seleccionar</th>
                    <th scope="col" className="px-4 py-3">Competencia</th>
                    <th scope="col" className="px-4 py-3">Factor</th>
                    <th scope="col" className="px-4 py-3">Pregunta</th>
                  </tr>
                  </thead>
                  <tbody>
                  {resultados.length === 0 && (
                      <tr>
                        <td colSpan={4} className="px-4 py-6 text-center text-slate-500">
                          No se encontraron preguntas con esos criterios.
                        </td>
                      </tr>
                  )}
                  {resultados.map((p) => (
                      <tr
                          key={p.id}
                          onClick={() => setSeleccionada(p)}
                          className={`cursor-pointer border-t border-slate-200 hover:bg-violet-50 ${seleccionada?.id === p.id ? "bg-violet-100" : ""}`}
                      >
                        <td className="px-4 py-3">
                          <input
                              type="radio"
                              name="seleccion"
                              aria-label={`Seleccionar la pregunta ${p.nombre}`}
                              checked={seleccionada?.id === p.id}
                              onChange={() => setSeleccionada(p)}
                          />
                        </td>
                        <td className="px-4 py-3">{p.nombreCompetencia}</td>
                        <td className="px-4 py-3">{p.nombreFactor}</td>
                        <td className="px-4 py-3">{p.nombre}</td>
                      </tr>
                  ))}
                  </tbody>
                </table>
              </div>

              <div className="mt-4 flex flex-wrap justify-end gap-3">
                <button
                    type="button"
                    disabled={!seleccionada}
                    onClick={() => setConfirmando(true)}
                    className={`${CLASE_BOTON} border border-slate-400 bg-slate-100 hover:bg-slate-200`}
                >
                  🗑 Eliminar
                </button>
                <button
                    type="button"
                    disabled={!seleccionada}
                    onClick={() => {
                      if (seleccionada) router.push(`/preguntas/${seleccionada.id}/editar`);
                    }}
                    className={`${CLASE_BOTON} border border-slate-400 bg-slate-100 hover:bg-slate-200`}
                >
                  ✎ Modificar
                </button>
              </div>
            </section>
        )}

        <div className="mt-8">
          <Link href="/menu" className={`${CLASE_BOTON} inline-block border border-slate-400 bg-slate-100 hover:bg-slate-200`}>
            Salir
          </Link>
        </div>

        {/* CU023, paso 2: confirmación */}
        <Dialogo
            abierto={confirmando}
            onCerrar={() => setConfirmando(false)}
            mensaje={`Los datos de la pregunta ${seleccionada?.nombre ?? ""} serán eliminados del sistema.`}
        >
          <button type="button" onClick={() => setConfirmando(false)} className={`${CLASE_BOTON} border border-slate-400 bg-slate-100 hover:bg-slate-200`}>
            CANCELAR
          </button>
          <button type="button" onClick={() => void confirmarBaja()} className={`${CLASE_BOTON} bg-brand-dark text-white hover:bg-indigo-900`}>
            ELIMINAR
          </button>
        </Dialogo>

        {/* CU023, paso 3: cartel de éxito */}
        <Dialogo abierto={mensajeBaja !== null} onCerrar={() => void aceptarBaja()} mensaje={mensajeBaja}>
          <button type="button" onClick={() => void aceptarBaja()} className={`${CLASE_BOTON} bg-brand-dark text-white hover:bg-indigo-900`}>
            ACEPTAR
          </button>
        </Dialogo>
      </div>
  );
}