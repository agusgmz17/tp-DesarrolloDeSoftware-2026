"use client";

import { useEffect ,useState, type FormEvent } from "react";
import { useRouter } from "next/navigation";
import Alerta from "@/components/Alerta";
import Cargando from "@/components/Cargando";
import Dialogo from "@/components/Dialogo";
import { ApiError } from "@/lib/api";
import {
  buscarCandidatos,
  competenciasDelPuesto,
  exportarExcel,
  finalizarEvaluacion,
  generarClaves,
  listarPuestos,
  validarCandidatos,
  type CandidatoBusqueda,
  type CandidatoConClave,
  type CompetenciaPuesto,
  type FiltrosCandidato,
  type PuestoEvaluable,
} from "@/lib/evaluaciones";

const FILTROS_VACIOS: FiltrosCandidato = { apellido: "", nombre: "", nroCandidato: "" };
const CLASE_CAMPO =
    "w-full rounded-full border border-slate-300 bg-white px-4 py-2.5 outline-none focus:border-brand focus:ring-2 focus:ring-brand/20";
const CLASE_BOTON =
    "rounded-full px-5 py-2.5 text-sm font-semibold disabled:cursor-not-allowed disabled:opacity-50";
const BOTON_SECUNDARIO = `${CLASE_BOTON} border border-slate-400 bg-slate-100 hover:bg-slate-200`;
const BOTON_PRIMARIO = `${CLASE_BOTON} bg-brand-dark text-white hover:bg-indigo-900`;

type Paso = "candidatos" | "puesto" | "claves";
type ErrorVisible = { mensaje: string; detalles: string[] };

/** CU025 – Evaluar candidatos: candidatos → función/puesto → claves → (opcional) Excel. */
export default function EvaluarCandidatos() {
  const router = useRouter();
  const [paso, setPaso] = useState<Paso>("candidatos");
  const [cargando, setCargando] = useState(false);
  const [error, setError] = useState<ErrorVisible | null>(null);

  // Paso 1: candidatos
  const [filtros, setFiltros] = useState<FiltrosCandidato>(FILTROS_VACIOS);
  const [resultados, setResultados] = useState<CandidatoBusqueda[] | null>(null);
  const [aEvaluar, setAEvaluar] = useState<CandidatoBusqueda[]>([]);
  const [marcadosBusqueda, setMarcadosBusqueda] = useState<Set<string>>(new Set());
  const [marcadosEvaluar, setMarcadosEvaluar] = useState<Set<string>>(new Set());

  // Paso 2: puesto
  const [puestos, setPuestos] = useState<PuestoEvaluable[]>([]);
  const [idPuesto, setIdPuesto] = useState<number | null>(null);
  const [competencias, setCompetencias] = useState<CompetenciaPuesto[] | null>(null);
  const [noEvaluable, setNoEvaluable] = useState<string | null>(null);

  // Paso 3: claves
  const [claves, setClaves] = useState<CandidatoConClave[]>([]);
  const [idEvaluacion, setIdEvaluacion] = useState<number | null>(null);
  const [exportando, setExportando] = useState(false);

  const nrosAEvaluar = aEvaluar.map((c) => c.nroCandidato);

  function mostrarError(err: unknown) {
    const apiError = err instanceof ApiError ? err : null;
    setError({
      mensaje: apiError?.message ?? "Ocurrió un error inesperado. Intente nuevamente.",
      detalles: apiError?.detalles ?? [],
    });
  }

  function reiniciar() {
    setPaso("candidatos");
    setError(null);
    setFiltros(FILTROS_VACIOS);
    setResultados(null);
    setAEvaluar([]);
    setMarcadosBusqueda(new Set());
    setMarcadosEvaluar(new Set());
    setIdPuesto(null);
    setCompetencias(null);
    setNoEvaluable(null);
    setClaves([]);
    setIdEvaluacion(null);
  }

  useEffect(() => {
    const alVolverDesdeCache = (e: PageTransitionEvent) => {
      if (e.persisted) reiniciar();
    };
    window.addEventListener("pageshow", alVolverDesdeCache);
    return () => window.removeEventListener("pageshow", alVolverDesdeCache);
  }, []);

  function cancelar() {
    reiniciar();
    router.push("/menu");
  }

  // ---------- Paso 1 ----------
  async function buscar(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setCargando(true);
    setError(null);
    try {
      setResultados(await buscarCandidatos(filtros));
      setMarcadosBusqueda(new Set());
    } catch (err) {
      mostrarError(err);
    } finally {
      setCargando(false);
    }
  }

  function alternar(conjunto: Set<string>, nro: string): Set<string> {
    const nuevo = new Set(conjunto);
    if (nuevo.has(nro)) nuevo.delete(nro);
    else nuevo.add(nro);
    return nuevo;
  }

  /** Pasos 4-5. */
  function agregar() {
    if (marcadosBusqueda.size === 0) {
      setError({ mensaje: "Se debe seleccionar UNO o MÁS candidatos", detalles: [] });
      return;
    }
    setError(null);
    const nuevos = (resultados ?? []).filter((c) => marcadosBusqueda.has(c.nroCandidato));
    setAEvaluar((actual) => [...actual, ...nuevos.filter((n) => !actual.some((a) => a.nroCandidato === n.nroCandidato))]);
    setMarcadosBusqueda(new Set());
  }

  /** 5.A. */
  function quitar() {
    setError(null);
    setAEvaluar((actual) => actual.filter((c) => !marcadosEvaluar.has(c.nroCandidato)));
    setMarcadosEvaluar(new Set());
  }

  /** Paso 6 / 6.A. */
  async function siguienteCandidatos() {
    setCargando(true);
    setError(null);
    try {
      await validarCandidatos(nrosAEvaluar);
      if (puestos.length === 0) setPuestos(await listarPuestos());
      setPaso("puesto");
    } catch (err) {
      mostrarError(err); // 6.A: se queda en el paso 4
    } finally {
      setCargando(false);
    }
  }

  // ---------- Paso 2 ----------
  /** Pasos 8-9. */
  async function elegirPuesto(valor: string) {
    setError(null);
    setCompetencias(null);
    setNoEvaluable(null);
    if (!valor) {
      setIdPuesto(null);
      return;
    }
    const id = Number(valor);
    setIdPuesto(id);
    setCargando(true);
    try {
      setCompetencias(await competenciasDelPuesto(id));
    } catch (err) {
      if (err instanceof ApiError && err.status === 409) {
        setNoEvaluable(err.message); // 9.A
      } else {
        mostrarError(err);
      }
    } finally {
      setCargando(false);
    }
  }

  /** Paso 10 / 10.A. */
  async function siguientePuesto() {
    if (idPuesto === null) {
      setError({ mensaje: "Se debe seleccionar una función o puesto", detalles: [] });
      return;
    }
    setCargando(true);
    setError(null);
    try {
      setClaves(await generarClaves(idPuesto, nrosAEvaluar));
      setPaso("claves");
    } catch (err) {
      mostrarError(err);
    } finally {
      setCargando(false);
    }
  }

  // ---------- Paso 3 ----------
  /** Pasos 12-13. */
  async function finalizar() {
    if (idPuesto === null) return;
    setCargando(true);
    setError(null);
    try {
      const generada = await finalizarEvaluacion(idPuesto, claves);
      setIdEvaluacion(generada.idEvaluacion);
    } catch (err) {
      mostrarError(err);
    } finally {
      setCargando(false);
    }
  }

  /** Pasos 15-17 (y 16.A: si cancela el selector, vuelve a preguntar). */
  async function exportar() {
    if (idEvaluacion === null) return;
    setExportando(true);
    setError(null);
    try {
      if (await exportarExcel(idEvaluacion)) {
        reiniciar();
        router.push("/menu");
      }
    } catch (err) {
      mostrarError(err);
    } finally {
      setExportando(false);
    }
  }

  const puestoElegido = puestos.find((p) => p.id === idPuesto);
  const alerta = error && (
      <div className="mb-4">
        <Alerta tipo="error" detalles={error.detalles}>
          {error.mensaje}
        </Alerta>
      </div>
  );

  return (
      <div>
        <h1 className="mb-6 text-2xl font-medium">Evaluar candidatos</h1>

        {paso === "candidatos" && (
            <>
              <form onSubmit={(e) => void buscar(e)} noValidate className="mb-6 rounded-2xl border border-slate-300 bg-white p-5 shadow-sm">
                <div className="grid gap-4 sm:grid-cols-3">
                  {(
                      [
                        ["apellido", "Apellido"],
                        ["nombre", "Nombre"],
                        ["nroCandidato", "Número de candidato"],
                      ] as const
                  ).map(([campo, etiqueta]) => (
                      <div key={campo}>
                        <label htmlFor={campo} className="mb-1.5 block text-sm font-semibold">{etiqueta}</label>
                        <input id={campo} type="text" autoComplete="off" value={filtros[campo]}
                               onChange={(e) => setFiltros({ ...filtros, [campo]: e.target.value })} className={CLASE_CAMPO} />
                      </div>
                  ))}
                </div>
                <div className="mt-5 flex justify-end">
                  <button type="submit" disabled={cargando} className={BOTON_PRIMARIO}>🔍 Buscar</button>
                </div>
              </form>

              {alerta}
              {cargando && <Cargando texto="Procesando…" />}

              {resultados && (
                  <TablaCandidatos
                      titulo="Candidatos encontrados"
                      candidatos={resultados.filter((c) => !nrosAEvaluar.includes(c.nroCandidato))}
                      marcados={marcadosBusqueda}
                      onAlternar={(nro) => setMarcadosBusqueda(alternar(marcadosBusqueda, nro))}
                      vacio="No se encontraron candidatos con esos criterios."
                  />
              )}
              <div className="my-4 flex justify-center">
                <button type="button" onClick={agregar} className={BOTON_SECUNDARIO}>⬇ Agregar</button>
              </div>

              <TablaCandidatos
                  titulo="Candidatos a evaluar"
                  candidatos={aEvaluar}
                  marcados={marcadosEvaluar}
                  onAlternar={(nro) => setMarcadosEvaluar(alternar(marcadosEvaluar, nro))}
                  vacio="Todavía no agregó candidatos."
              />
              <div className="mt-4 flex flex-wrap justify-end gap-3">
                <button type="button" onClick={cancelar} className={BOTON_SECUNDARIO}>Cancelar</button>
                <button type="button" onClick={quitar} disabled={marcadosEvaluar.size === 0} className={BOTON_SECUNDARIO}>⬆ Quitar</button>
                <button type="button" onClick={() => void siguienteCandidatos()} disabled={cargando} className={BOTON_PRIMARIO}>Siguiente</button>
              </div>
            </>
        )}

        {paso === "puesto" && (
            <>
              <div className="mb-6 rounded-2xl border border-slate-300 bg-white p-5 shadow-sm">
                <label htmlFor="puesto" className="mb-1.5 block text-sm font-semibold">Función o puesto</label>
                <select id="puesto" value={idPuesto ?? ""} onChange={(e) => void elegirPuesto(e.target.value)} className={CLASE_CAMPO}>
                  <option value="">Seleccione una función o puesto</option>
                  {puestos.map((p) => (
                      <option key={p.id} value={p.id}>{p.nombrePuesto} – {p.empresa}</option>
                  ))}
                </select>
                {puestoElegido && (
                    <p className="mt-3 text-sm text-slate-600">
                      Función: <strong>{puestoElegido.nombrePuesto}</strong> · Empresa: <strong>{puestoElegido.empresa}</strong>
                    </p>
                )}
              </div>

              {alerta}
              {cargando && <Cargando texto="Procesando…" />}

              {competencias && (
                  <section aria-label="Competencias del puesto" className="mb-6 overflow-x-auto rounded-2xl border border-slate-300 bg-white shadow-sm">
                    <table className="w-full text-left text-sm">
                      <thead className="bg-slate-100">
                      <tr>
                        <th scope="col" className="px-4 py-3">Competencia</th>
                        <th scope="col" className="px-4 py-3">Ponderación requerida</th>
                      </tr>
                      </thead>
                      <tbody>
                      {competencias.map((c) => (
                          <tr key={c.idCompetencia} className="border-t border-slate-200">
                            <td className="px-4 py-3">{c.nombreCompetencia}</td>
                            <td className="px-4 py-3">{c.ponderacionRequerida ?? "—"}</td>
                          </tr>
                      ))}
                      </tbody>
                    </table>
                  </section>
              )}

              <div className="flex flex-wrap justify-end gap-3">
                <button
                    type="button"
                    onClick={() => {
                      setError(null);
                      setNoEvaluable(null);
                      setIdPuesto(null);
                      setCompetencias(null);
                      setPaso("candidatos");
                    }}
                    className={BOTON_SECUNDARIO}
                >
                  Atrás
                </button>
                <button type="button" onClick={() => void siguientePuesto()} disabled={cargando} className={BOTON_PRIMARIO}>Siguiente</button>
              </div>

              {/* 9.A: competencias que no pueden evaluarse → el CU termina */}
              <Dialogo abierto={noEvaluable !== null} onCerrar={cancelar} mensaje={noEvaluable}>
                <button type="button" onClick={cancelar} className={BOTON_PRIMARIO}>ACEPTAR</button>
              </Dialogo>
            </>
        )}

        {paso === "claves" && (
            <>
              {alerta}
              {cargando && <Cargando texto="Guardando…" />}
              <p className="mb-3 text-sm text-slate-600">
                Función: <strong>{puestoElegido?.nombrePuesto}</strong> · Empresa: <strong>{puestoElegido?.empresa}</strong>
              </p>
              <section aria-label="Candidatos con claves" className="overflow-x-auto rounded-2xl border border-slate-300 bg-white shadow-sm">
                <table className="w-full text-left text-sm">
                  <thead className="bg-slate-100">
                  <tr>
                    <th scope="col" className="px-4 py-3">Apellido</th>
                    <th scope="col" className="px-4 py-3">Nombre</th>
                    <th scope="col" className="px-4 py-3">Tipo documento</th>
                    <th scope="col" className="px-4 py-3">Nro. documento</th>
                    <th scope="col" className="px-4 py-3">Clave de ingreso</th>
                  </tr>
                  </thead>
                  <tbody>
                  {claves.map((c) => (
                      <tr key={c.nroCandidato} className="border-t border-slate-200">
                        <td className="px-4 py-3">{c.apellido}</td>
                        <td className="px-4 py-3">{c.nombre}</td>
                        <td className="px-4 py-3">{c.tipoDocumento}</td>
                        <td className="px-4 py-3">{c.nroDocumento}</td>
                        <td className="px-4 py-3 font-mono tracking-wider">{c.claveIngreso}</td>
                      </tr>
                  ))}
                  </tbody>
                </table>
              </section>
              <div className="mt-4 flex flex-wrap justify-end gap-3">
                <button type="button" onClick={cancelar} disabled={cargando || idEvaluacion !== null} className={BOTON_SECUNDARIO}>Cancelar</button>
                <button type="button" onClick={() => void finalizar()} disabled={cargando || idEvaluacion !== null} className={BOTON_PRIMARIO}>Finalizar</button>
              </div>

              {/* Paso 13: la evaluación ya se guardó; se pregunta por el Excel */}
              <Dialogo abierto={idEvaluacion !== null} onCerrar={() => undefined}
                       mensaje="La evaluación se guardó correctamente. ¿Desea exportar la lista de candidatos con sus claves a un archivo Excel?">
                {error && <p role="alert" className="w-full text-sm text-red-700">{error.mensaje}</p>}
                <button type="button" onClick={cancelar} disabled={exportando} className={BOTON_SECUNDARIO}>NO</button>
                <button type="button" onClick={() => void exportar()} disabled={exportando} className={BOTON_PRIMARIO}>SÍ</button>
              </Dialogo>
            </>
        )}
      </div>
  );
}

function TablaCandidatos({
                           titulo, candidatos, marcados, onAlternar, vacio,
                         }: {
  titulo: string;
  candidatos: CandidatoBusqueda[];
  marcados: Set<string>;
  onAlternar: (nro: string) => void;
  vacio: string;
}) {
  return (
      <section aria-label={titulo}>
        <h2 className="mb-2 text-lg font-semibold">{titulo}</h2>
        <div className="max-h-72 overflow-auto rounded-2xl border border-slate-300 bg-white shadow-sm">
          <table className="w-full text-left text-sm">
            <thead className="sticky top-0 bg-slate-100">
            <tr>
              <th scope="col" className="w-20 px-4 py-3">Elegir</th>
              <th scope="col" className="px-4 py-3">N°</th>
              <th scope="col" className="px-4 py-3">Apellido</th>
              <th scope="col" className="px-4 py-3">Nombre</th>
              <th scope="col" className="px-4 py-3">Documento</th>
            </tr>
            </thead>
            <tbody>
            {candidatos.length === 0 && (
                <tr><td colSpan={5} className="px-4 py-5 text-center text-slate-500">{vacio}</td></tr>
            )}
            {candidatos.map((c) => (
                <tr key={c.nroCandidato} className="border-t border-slate-200">
                  <td className="px-4 py-2.5">
                    <input type="checkbox" aria-label={`Elegir a ${c.apellido} ${c.nombre}`}
                           checked={marcados.has(c.nroCandidato)} onChange={() => onAlternar(c.nroCandidato)} />
                  </td>
                  <td className="px-4 py-2.5">{c.nroCandidato}</td>
                  <td className="px-4 py-2.5">{c.apellido}</td>
                  <td className="px-4 py-2.5">{c.nombre}</td>
                  <td className="px-4 py-2.5">{c.tipoDocumento} {c.nroDocumento}</td>
                </tr>
            ))}
            </tbody>
          </table>
        </div>
      </section>
  );
}