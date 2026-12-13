"use client";

import { useEffect, useRef, useState, type FormEvent } from "react";
import { useRouter } from "next/navigation";
import Alerta from "@/components/Alerta";
import Cargando from "@/components/Cargando";
import Dialogo from "@/components/Dialogo";
import { ApiError } from "@/lib/api";
import { listarCompetencias, type Competencia } from "@/lib/competencias";
import { crearPuesto } from "@/lib/puestos";

type FilaCompetencia = {
    clave: number;
    idCompetencia: string;
    ponderacion: string;
};

type ErrorVisible = { mensaje: string; detalles: string[] };

/** CU009 – Dar de alta puesto o función. */
export default function NuevoPuestoPage() {
    const router = useRouter();
    const inputCodigoRef = useRef<HTMLInputElement>(null);
    const siguienteClave = useRef(2);

    const [competencias, setCompetencias] = useState<Competencia[]>([]);
    const [cargandoCompetencias, setCargandoCompetencias] = useState(true);

    const [codigo, setCodigo] = useState("");
    const [nombrePuesto, setNombrePuesto] = useState("");
    const [descripcion, setDescripcion] = useState("");
    const [empresa, setEmpresa] = useState("");
    const [filas, setFilas] = useState<FilaCompetencia[]>([
        { clave: 1, idCompetencia: "", ponderacion: "" },
    ]);

    const [enviando, setEnviando] = useState(false);
    const [error, setError] = useState<ErrorVisible | null>(null);
    const [nombreCreado, setNombreCreado] = useState<string | null>(null);

    useEffect(() => {
        let activo = true;
        listarCompetencias()
            .then((lista) => {
                if (activo) setCompetencias(lista);
            })
            .catch((e) => {
                if (!activo) return;
                const apiError = e instanceof ApiError ? e : null;
                setError({
                    mensaje: apiError?.message ?? "No se pudieron cargar las competencias disponibles.",
                    detalles: apiError?.detalles ?? [],
                });
            })
            .finally(() => {
                if (activo) setCargandoCompetencias(false);
            });
        return () => {
            activo = false;
        };
    }, []);

    function agregarLinea() {
        const clave = siguienteClave.current++;
        setFilas((prev) => [...prev, { clave, idCompetencia: "", ponderacion: "" }]);
    }

    function quitarLinea(clave: number) {
        setFilas((prev) => (prev.length > 1 ? prev.filter((f) => f.clave !== clave) : prev));
    }

    function actualizarFila(clave: number, campo: "idCompetencia" | "ponderacion", valor: string) {
        setFilas((prev) => prev.map((f) => (f.clave === clave ? { ...f, [campo]: valor } : f)));
    }

    function limpiarFormulario() {
        const clave = siguienteClave.current++;
        setCodigo("");
        setNombrePuesto("");
        setDescripcion("");
        setEmpresa("");
        setFilas([{ clave, idCompetencia: "", ponderacion: "" }]);
        setError(null);
        setNombreCreado(null);
        setTimeout(() => inputCodigoRef.current?.focus(), 0);
    }

    function volverAlMenu() {
        const clave = siguienteClave.current++;
        setCodigo("");
        setNombrePuesto("");
        setDescripcion("");
        setEmpresa("");
        setFilas([{ clave, idCompetencia: "", ponderacion: "" }]);
        setError(null);
        setNombreCreado(null);
        router.push("/menu");
    }

    async function manejarSubmit(evento: FormEvent) {
        evento.preventDefault();
        setError(null);

        const errores: string[] = [];
        if (!codigo.trim()) errores.push("Debe ingresar el código del puesto.");
        if (!nombrePuesto.trim()) errores.push("Debe ingresar el nombre del puesto.");
        if (!descripcion.trim()) errores.push("Debe ingresar la descripción del puesto.");
        if (!empresa.trim()) errores.push("Debe ingresar el nombre de la empresa.");

        const idsVistos = new Set<string>();
        let faltaCompetencia = false;
        let hayRepetida = false;
        let ponderacionInvalida = false;

        for (const fila of filas) {
            if (!fila.idCompetencia) {
                faltaCompetencia = true;
            } else if (idsVistos.has(fila.idCompetencia)) {
                hayRepetida = true;
            } else {
                idsVistos.add(fila.idCompetencia);
            }

            const pond = Number(fila.ponderacion);
            if (fila.ponderacion.trim() === "" || Number.isNaN(pond) || pond < 0 || pond > 10) {
                ponderacionInvalida = true;
            }
        }

        if (faltaCompetencia) errores.push("Debe seleccionar una competencia en cada fila de la grilla.");
        if (hayRepetida) errores.push("Cada competencia puede figurar una sola vez en el puesto.");
        if (ponderacionInvalida) errores.push("Las ponderaciones deben ser valores entre 0 y 10.");

        if (errores.length > 0) {
            setError({ mensaje: "Debe completar todos los campos obligatorios.", detalles: errores });
            return;
        }

        setEnviando(true);
        try {
            const creado = await crearPuesto({
                codigo: codigo.trim().toUpperCase(),
                nombrePuesto: nombrePuesto.trim().toUpperCase(),
                descripcion: descripcion.trim().toUpperCase(),
                empresa: empresa.trim().toUpperCase(),
                competencias: filas.map((f) => ({
                    idCompetencia: Number(f.idCompetencia),
                    ponderacionRequerida: Number(f.ponderacion),
                })),
            });
            setNombreCreado(creado.nombrePuesto);
        } catch (e) {
            const apiError = e instanceof ApiError ? e : null;
            setError({
                mensaje: apiError?.message ?? "Ocurrió un error inesperado. Intente nuevamente.",
                detalles: apiError?.detalles ?? [],
            });
        } finally {
            setEnviando(false);
        }
    }

    if (cargandoCompetencias) {
        return <Cargando texto="Cargando competencias..." />;
    }

    return (
        <div className="max-w-3xl">
            <h1 className="mb-2 text-2xl font-medium">Dar de alta puesto o función</h1>
            <p className="mb-6 text-sm text-slate-600">
                Complete los datos del puesto y asigne las competencias requeridas con su ponderación (0 a 10). Los campos literales se registran en mayúsculas.
            </p>

            <form onSubmit={manejarSubmit} noValidate className="space-y-4">
                {error && (
                    <Alerta tipo="error" detalles={error.detalles}>
                        {error.mensaje}
                    </Alerta>
                )}

                <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
                    <div>
                        <label htmlFor="codigo" className="mb-1 block text-sm font-medium">
                            Código (*)
                        </label>
                        <input
                            ref={inputCodigoRef}
                            id="codigo"
                            type="text"
                            maxLength={20}
                            value={codigo}
                            onChange={(e) => setCodigo(e.target.value.toUpperCase())}
                            placeholder="Ej.: PUE01"
                            className="block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
                        />
                    </div>

                    <div>
                        <label htmlFor="nombrePuesto" className="mb-1 block text-sm font-medium">
                            Nombre del puesto (*)
                        </label>
                        <input
                            id="nombrePuesto"
                            type="text"
                            maxLength={100}
                            value={nombrePuesto}
                            onChange={(e) => setNombrePuesto(e.target.value.toUpperCase())}
                            placeholder="Ej.: ANALISTA PROGRAMADOR"
                            className="block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
                        />
                    </div>
                </div>

                <div>
                    <label htmlFor="empresa" className="mb-1 block text-sm font-medium">
                        Empresa (*)
                    </label>
                    <input
                        id="empresa"
                        type="text"
                        maxLength={100}
                        value={empresa}
                        onChange={(e) => setEmpresa(e.target.value.toUpperCase())}
                        placeholder="Ej.: TECH SOLUTIONS S.A."
                        className="block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
                    />
                </div>

                <div>
                    <label htmlFor="descripcion" className="mb-1 block text-sm font-medium">
                        Descripción (*)
                    </label>
                    <textarea
                        id="descripcion"
                        rows={3}
                        maxLength={500}
                        value={descripcion}
                        onChange={(e) => setDescripcion(e.target.value.toUpperCase())}
                        placeholder="Ingrese la descripción del puesto"
                        className="block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
                    />
                </div>

                <div>
                    <div className="mb-2 flex items-center justify-between">
                        <span className="text-sm font-medium">Características del puesto (*)</span>
                        <button
                            type="button"
                            onClick={agregarLinea}
                            className="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-xs font-medium hover:bg-slate-50"
                        >
                            + Agregar línea
                        </button>
                    </div>

                    <div className="overflow-hidden rounded-lg border border-slate-300 bg-white">
                        <table className="w-full text-left text-sm">
                            <thead className="border-b border-slate-200 bg-slate-50 text-xs uppercase text-slate-600">
                            <tr>
                                <th className="px-3 py-2">Competencia</th>
                                <th className="w-36 px-3 py-2">Ponderación (0-10)</th>
                                <th className="w-24 px-3 py-2 text-right">Acción</th>
                            </tr>
                            </thead>
                            <tbody className="divide-y divide-slate-200">
                            {filas.map((fila, idx) => (
                                <tr key={fila.clave}>
                                    <td className="px-3 py-2">
                                        <select
                                            aria-label={`Competencia fila ${idx + 1}`}
                                            value={fila.idCompetencia}
                                            onChange={(e) => actualizarFila(fila.clave, "idCompetencia", e.target.value)}
                                            className="block w-full rounded-lg border border-slate-300 bg-white px-2.5 py-1.5 text-sm"
                                        >
                                            <option value="">Seleccione una competencia</option>
                                            {competencias.map((c) => (
                                                <option key={c.id} value={c.id}>
                                                    {c.codigo} - {c.nombre}
                                                </option>
                                            ))}
                                        </select>
                                    </td>
                                    <td className="px-3 py-2">
                                        <input
                                            aria-label={`Ponderación fila ${idx + 1}`}
                                            type="number"
                                            min={0}
                                            max={10}
                                            step="0.5"
                                            value={fila.ponderacion}
                                            onChange={(e) => actualizarFila(fila.clave, "ponderacion", e.target.value)}
                                            placeholder="0 a 10"
                                            className="block w-full rounded-lg border border-slate-300 bg-white px-2.5 py-1.5 text-sm"
                                        />
                                    </td>
                                    <td className="px-3 py-2 text-right">
                                        <button
                                            type="button"
                                            onClick={() => quitarLinea(fila.clave)}
                                            disabled={filas.length === 1}
                                            className="rounded-lg border border-slate-300 px-2.5 py-1 text-xs font-medium text-slate-700 hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-40"
                                        >
                                            Quitar
                                        </button>
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    </div>
                </div>

                <div className="flex gap-3 pt-2">
                    <button
                        type="submit"
                        disabled={enviando}
                        className="rounded-lg bg-brand px-4 py-2 text-sm font-medium text-white hover:bg-brand-dark disabled:cursor-not-allowed disabled:opacity-50"
                    >
                        {enviando ? "Guardando..." : "Aceptar"}
                    </button>
                    <button
                        type="button"
                        onClick={volverAlMenu}
                        className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium hover:bg-slate-50"
                    >
                        Cancelar
                    </button>
                </div>
            </form>

            <Dialogo
                abierto={nombreCreado !== null}
                onCerrar={limpiarFormulario}
                mensaje={`El puesto ${nombreCreado ?? ""} se ha creado correctamente. ¿Desea cargar otro?`}
            >
                <button
                    type="button"
                    onClick={volverAlMenu}
                    className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium hover:bg-slate-50"
                >
                    NO
                </button>
                <button
                    type="button"
                    onClick={limpiarFormulario}
                    className="rounded-lg bg-brand px-4 py-2 text-sm font-medium text-white hover:bg-brand-dark"
                >
                    SI
                </button>
            </Dialogo>
        </div>
    );
}