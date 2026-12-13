"use client";

import { useState, type FormEvent } from "react";
import { useRouter } from "next/navigation";
import Alerta from "@/components/Alerta";
import Cargando from "@/components/Cargando";
import { ApiError } from "@/lib/api";
import {
  buscarPuestos,
  codigoEvaluacion,
  emitirOrdenMerito,
  listarEvaluaciones,
  type CandidatoMerito,
  type CriteriosPuesto,
  type EvaluacionResumen,
  type PuestoMerito,
  type ReporteOrdenMerito,
} from "@/lib/ordenMerito";

const CRITERIOS_VACIOS: CriteriosPuesto = { codigo: "", puesto: "", empresa: "" };
const CLASE_CAMPO =
    "w-full rounded-full border border-slate-300 bg-white px-4 py-2.5 outline-none focus:border-brand focus:ring-2 focus:ring-brand/20";
const CLASE_BOTON =
    "rounded-full px-5 py-2.5 text-sm font-semibold disabled:cursor-not-allowed disabled:opacity-50";
const BOTON_SECUNDARIO = `${CLASE_BOTON} border border-slate-400 bg-slate-100 hover:bg-slate-200`;
const BOTON_PRIMARIO = `${CLASE_BOTON} bg-brand-dark text-white hover:bg-indigo-900`;

type Error = { mensaje: string; detalles: string[] };

function formatearFecha(iso: string | null): string {
  if (!iso) return "—";
  return new Date(iso).toLocaleString("es-AR", { dateStyle: "short", timeStyle: "short" });
}

const ETIQUETA_ESTADO: Record<string, string> = {
  ACTIVO: "Activo",
  EN_PROCESO: "En proceso",
  INCOMPLETO: "Incompleto",
  SIN_CONTESTAR: "Sin contestar",
  COMPLETO: "Completo",
};

/** Observación (2) del CU: los datos adicionales dependen del estado del cuestionario. */
function datosAdicionales(c: CandidatoMerito): string {
  const inicio = `Inicio: ${formatearFecha(c.fechaInicio)}`;
  const accesos = `Accesos: ${c.cantidadAccesos ?? 0}`;
  if (c.estadoCuestionario === "COMPLETO") return `${inicio} · Fin: ${formatearFecha(c.fechaFin)} · ${accesos}`;
  return `${inicio} · Último cambio de estado: ${formatearFecha(c.fechaUltimoCambioEstado)} · ${accesos}`;
}

/** CU028 – Emitir orden de mérito. */
export default function OrdenMerito() {
  const router = useRouter();
  const [criterios, setCriterios] = useState<CriteriosPuesto>(CRITERIOS_VACIOS);
  const [puestos, setPuestos] = useState<PuestoMerito[] | null>(null);
  const [puestoSel, setPuestoSel] = useState<PuestoMerito | null>(null);
  const [evaluaciones, setEvaluaciones] = useState<EvaluacionResumen[] | null>(null);
  const [elegidas, setElegidas] = useState<Set<number>>(new Set());
  const [reporte, setReporte] = useState<ReporteOrdenMerito | null>(null);
  const [cargando, setCargando] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  function mostrarError(err: unknown) {
    const apiError = err instanceof ApiError ? err : null;
    setError({
      mensaje: apiError?.message ?? "Ocurrió un error inesperado. Intente nuevamente.",
      detalles: apiError?.detalles ?? [],
    });
  }

  function salirAlMenu() {
    setCriterios(CRITERIOS_VACIOS);
    setPuestos(null);
    setPuestoSel(null);
    setEvaluaciones(null);
    setElegidas(new Set());
    setReporte(null);
    setError(null);
    router.push("/menu");
  }

  async function buscar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    if (!criterios.codigo.trim() && !criterios.puesto.trim() && !criterios.empresa.trim()) {
      setError({ mensaje: "Debe completarse al menos un criterio de búsqueda", detalles: [] });
      return;
    }
    setCargando(true);
    setError(null);
    try {
      setPuestos(await buscarPuestos(criterios));
      setPuestoSel(null);
    } catch (err) {
      mostrarError(err);
    } finally {
      setCargando(false);
    }
  }

  /** Paso 5-6: el actor elige "Emitir el orden de mérito" de un puesto. */
  async function elegirPuesto(p: PuestoMerito) {
    setCargando(true);
    setError(null);
    try {
      const lista = await listarEvaluaciones(p.id);
      setPuestoSel(p);
      setEvaluaciones(lista);
      setElegidas(new Set());
    } catch (err) {
      // 6.A: sin evaluaciones → mensaje y se vuelve a la grilla (paso 4).
      mostrarError(err);
    } finally {
      setCargando(false);
    }
  }

  async function emitir(todas: boolean) {
    if (!puestoSel) return;
    setCargando(true);
    setError(null);
    try {
      setReporte(await emitirOrdenMerito(puestoSel.id, todas ? [] : [...elegidas]));
    } catch (err) {
      mostrarError(err);
    } finally {
      setCargando(false);
    }
  }

  function alternar(id: number) {
    const nuevo = new Set(elegidas);
    if (nuevo.has(id)) nuevo.delete(id);
    else nuevo.add(id);
    setElegidas(nuevo);
  }

  const alerta = error && (
      <div className="mb-4 print:hidden">
        <Alerta tipo="error" detalles={error.detalles}>
          {error.mensaje}
        </Alerta>
      </div>
  );

  // ---------- Paso 7: reporte ----------
  if (reporte) {
    return (
        <div>
          <style>{`@media print { header, nav { display: none !important; } }`}</style>
          <h1 className="mb-1 text-2xl font-medium">Orden de mérito</h1>
          <p className="mb-1 text-sm text-slate-600">
            {reporte.puesto.codigo} · {reporte.puesto.nombrePuesto} · {reporte.puesto.empresa}
          </p>
          <p className="mb-6 text-sm text-slate-600">
            Evaluaciones: {reporte.evaluaciones.map(codigoEvaluacion).join(", ")} · Emitido: {formatearFecha(reporte.fechaEmision)}
          </p>

          <TablaCandidatos titulo="Orden de mérito (alcanzaron las ponderaciones mínimas)" candidatos={reporte.aprobados} conPosicion vacio="Ningún candidato alcanzó las ponderaciones mínimas." />
          <TablaCandidatos titulo="No alcanzaron las ponderaciones mínimas" candidatos={reporte.noAlcanzaron} mostrarFaltantes vacio="Sin candidatos en esta situación." />
          {reporte.restoPorEstado.map((g) => (
              <TablaCandidatos key={g.estado} titulo={`Cuestionario ${ETIQUETA_ESTADO[g.estado] ?? g.estado}`} candidatos={g.candidatos} />
          ))}

          <div className="mt-6 flex flex-wrap gap-3 print:hidden">
            <button type="button" onClick={() => window.print()} className={BOTON_PRIMARIO}>
              🖨 Imprimir
            </button>
            <button type="button" onClick={() => setReporte(null)} className={BOTON_SECUNDARIO}>
              Volver
            </button>
            <button type="button" onClick={salirAlMenu} className={BOTON_SECUNDARIO}>
              Salir al menú
            </button>
          </div>
        </div>
    );
  }

  // ---------- Paso 6: elegir evaluaciones ----------
  if (puestoSel && evaluaciones) {
    return (
        <div>
          <h1 className="mb-1 text-2xl font-medium">Seleccione las evaluaciones</h1>
          <p className="mb-6 text-sm text-slate-600">
            {puestoSel.codigo} · {puestoSel.nombrePuesto} · {puestoSel.empresa}
          </p>
          {alerta}
          {cargando && <Cargando texto="Emitiendo…" />}
          <div className="overflow-x-auto rounded-2xl border border-slate-300 bg-white shadow-sm">
            <table className="w-full text-left text-sm">
              <thead className="bg-slate-100">
              <tr>
                <th scope="col" className="w-24 px-4 py-3">Elegir</th>
                <th scope="col" className="px-4 py-3">Evaluación</th>
                <th scope="col" className="px-4 py-3">Fecha</th>
                <th scope="col" className="px-4 py-3">Candidatos</th>
                <th scope="col" className="px-4 py-3">Completos</th>
              </tr>
              </thead>
              <tbody>
              {evaluaciones.map((ev) => (
                  <tr key={ev.id} className="border-t border-slate-200">
                    <td className="px-4 py-3">
                      <input
                          type="checkbox"
                          aria-label={`Elegir la evaluación ${codigoEvaluacion(ev.id)}`}
                          checked={elegidas.has(ev.id)}
                          onChange={() => alternar(ev.id)}
                      />
                    </td>
                    <td className="px-4 py-3">{codigoEvaluacion(ev.id)}</td>
                    <td className="px-4 py-3">{formatearFecha(ev.fechaCreacion)}</td>
                    <td className="px-4 py-3">{ev.cantidadCandidatos}</td>
                    <td className="px-4 py-3">
                      {ev.cuestionariosCompletos} / {ev.cantidadCandidatos}
                      {ev.completa ? " ✔" : ""}
                    </td>
                  </tr>
              ))}
              </tbody>
            </table>
          </div>
          <div className="mt-4 flex flex-wrap justify-end gap-3">
            <button type="button" onClick={() => setPuestoSel(null)} className={BOTON_SECUNDARIO}>
              Cancelar
            </button>
            <button type="button" disabled={cargando} onClick={() => void emitir(true)} className={BOTON_SECUNDARIO}>
              Todas
            </button>
            <button type="button" disabled={cargando || elegidas.size === 0} onClick={() => void emitir(false)} className={BOTON_PRIMARIO}>
              Emitir orden de mérito
            </button>
          </div>
        </div>
    );
  }

  // ---------- Pasos 2-5: búsqueda ----------
  return (
      <div>
        <h1 className="mb-6 text-2xl font-medium">Orden de mérito</h1>

        <form onSubmit={(e) => void buscar(e)} noValidate className="mb-6 rounded-2xl border border-slate-300 bg-white p-5 shadow-sm">
          <div className="grid gap-4 sm:grid-cols-3">
            {(
                [
                  ["codigo", "Código", "Ingrese código"],
                  ["puesto", "Nombre del puesto", "Ingrese puesto"],
                  ["empresa", "Empresa", "Ingrese empresa"],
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
            <button type="submit" disabled={cargando} className={BOTON_PRIMARIO}>
              🔍 Buscar
            </button>
          </div>
        </form>

        {alerta}
        {cargando && <Cargando texto="Procesando…" />}

        {!cargando && puestos && (
            <section aria-label="Puestos encontrados" className="overflow-x-auto rounded-2xl border border-slate-300 bg-white shadow-sm">
              <table className="w-full text-left text-sm">
                <thead className="bg-slate-100">
                <tr>
                  <th scope="col" className="px-4 py-3">Código</th>
                  <th scope="col" className="px-4 py-3">Puesto</th>
                  <th scope="col" className="px-4 py-3">Empresa</th>
                  <th scope="col" className="px-4 py-3">Candidatos</th>
                  <th scope="col" className="px-4 py-3">Evaluaciones completas</th>
                  <th scope="col" className="px-4 py-3"><span className="sr-only">Acción</span></th>
                </tr>
                </thead>
                <tbody>
                {puestos.length === 0 && (
                    <tr>
                      <td colSpan={6} className="px-4 py-6 text-center text-slate-500">
                        No se encontraron puestos con esos criterios.
                      </td>
                    </tr>
                )}
                {puestos.map((p) => (
                    <tr key={p.id} className="border-t border-slate-200">
                      <td className="px-4 py-3">{p.codigo}</td>
                      <td className="px-4 py-3">{p.nombrePuesto}</td>
                      <td className="px-4 py-3">{p.empresa}</td>
                      <td className="px-4 py-3">{p.cantidadCandidatos}</td>
                      <td className="px-4 py-3">{p.evaluacionesCompletas}</td>
                      <td className="px-4 py-3">
                        <button type="button" onClick={() => void elegirPuesto(p)} className={BOTON_SECUNDARIO}>
                          Emitir el orden de mérito
                        </button>
                      </td>
                    </tr>
                ))}
                </tbody>
              </table>
            </section>
        )}

        <div className="mt-8">
          <button type="button" onClick={salirAlMenu} className={BOTON_SECUNDARIO}>
            Cancelar
          </button>
        </div>
      </div>
  );
}

function TablaCandidatos({
                           titulo,
                           candidatos,
                           conPosicion = false,
                           mostrarFaltantes = false,
                           vacio,
                         }: {
  titulo: string;
  candidatos: CandidatoMerito[];
  conPosicion?: boolean;
  mostrarFaltantes?: boolean;
  vacio?: string;
}) {
  if (candidatos.length === 0 && !vacio) return null;
  return (
      <section className="mb-6" aria-label={titulo}>
        <h2 className="mb-2 text-lg font-semibold">{titulo}</h2>
        <div className="overflow-x-auto rounded-2xl border border-slate-300 bg-white shadow-sm print:shadow-none">
          <table className="w-full text-left text-sm">
            <thead className="bg-slate-100">
            <tr>
              {conPosicion && <th scope="col" className="px-3 py-2">#</th>}
              <th scope="col" className="px-3 py-2">Documento</th>
              <th scope="col" className="px-3 py-2">Apellido</th>
              <th scope="col" className="px-3 py-2">Nombre</th>
              <th scope="col" className="px-3 py-2">Puntaje</th>
              <th scope="col" className="px-3 py-2">Datos adicionales</th>
              {mostrarFaltantes && <th scope="col" className="px-3 py-2">No alcanzó</th>}
            </tr>
            </thead>
            <tbody>
            {candidatos.length === 0 && (
                <tr>
                  <td colSpan={7} className="px-3 py-4 text-center text-slate-500">{vacio}</td>
                </tr>
            )}
            {candidatos.map((c, i) => (
                <tr key={`${c.tipoDocumento}-${c.nroDocumento}-${i}`} className="border-t border-slate-200">
                  {conPosicion && <td className="px-3 py-2">{i + 1}</td>}
                  <td className="px-3 py-2">{c.tipoDocumento} {c.nroDocumento}</td>
                  <td className="px-3 py-2">{c.apellido}</td>
                  <td className="px-3 py-2">{c.nombre}</td>
                  <td className="px-3 py-2">{c.puntajeObtenido !== null ? c.puntajeObtenido.toFixed(2) : "—"}</td>
                  <td className="px-3 py-2 text-xs text-slate-600">{datosAdicionales(c)}</td>
                  {mostrarFaltantes && <td className="px-3 py-2 text-xs">{c.competenciasNoAlcanzadas.join(", ")}</td>}
                </tr>
            ))}
            </tbody>
          </table>
        </div>
      </section>
  );
}


