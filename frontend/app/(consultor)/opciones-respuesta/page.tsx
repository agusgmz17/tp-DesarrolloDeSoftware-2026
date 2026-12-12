"use client";

import { useEffect, useState, type FormEvent } from "react";
import Link from "next/link";
import Alerta from "@/components/Alerta";
import Cargando from "@/components/Cargando";
import { ApiError } from "@/lib/api";
import { buscarOpcionesRespuesta, type OpcionDeRespuesta } from "@/lib/opcionesRespuesta";

const POR_PAGINA = 6;
const CLASE_CAMPO =
    "w-full rounded-full border border-slate-300 bg-white px-4 py-2.5 outline-none focus:border-brand focus:ring-2 focus:ring-brand/20";
const CLASE_BOTON =
    "rounded-full px-5 py-2.5 text-sm font-semibold disabled:cursor-not-allowed disabled:opacity-50";

/** CU024 – Gestionar opciones de respuesta. */
export default function GestionarOpcionesRespuesta() {
    const [nombre, setNombre] = useState("");
    const [resultados, setResultados] = useState<OpcionDeRespuesta[] | null>(null);
    const [pagina, setPagina] = useState(1);
    const [seleccionada, setSeleccionada] = useState<OpcionDeRespuesta | null>(null);
    const [cargando, setCargando] = useState(false);
    const [error, setError] = useState<{ mensaje: string; detalles: string[] } | null>(null);

    useEffect(() => {
        const limpiar = () => {
            setNombre("");
            setResultados(null);
            setPagina(1);
            setSeleccionada(null);
            setError(null);
        };

        const alVolverDesdeCache = (e: PageTransitionEvent) => {
            if (e.persisted) limpiar();
        };

        window.addEventListener("pageshow", alVolverDesdeCache);
        return () => {
            window.removeEventListener("pageshow", alVolverDesdeCache);
            limpiar();
        };
    }, []);

    async function ejecutarBusqueda(filtro: string) {
        setCargando(true);
        setError(null);
        try {
            const encontradas = await buscarOpcionesRespuesta(filtro);
            setResultados(encontradas);
            setPagina(1);
            setSeleccionada(null);
        } catch (err) {
            const apiError = err instanceof ApiError ? err : null;
            setError({
                mensaje: apiError?.message ?? "Ocurrió un error inesperado. Intente nuevamente.",
                detalles: apiError?.detalles ?? [],
            });
        } finally {
            setCargando(false);
        }
    }

    function buscar(e: FormEvent<HTMLFormElement>) {
        e.preventDefault();
        void ejecutarBusqueda(nombre);
    }

    const totalPaginas = resultados ? Math.max(1, Math.ceil(resultados.length / POR_PAGINA)) : 1;
    const inicio = (pagina - 1) * POR_PAGINA;
    const visibles = resultados ? resultados.slice(inicio, inicio + POR_PAGINA) : [];

    return (
        <div>
            <h1 className="mb-6 text-2xl font-medium">Gestionar opciones de respuesta</h1>

            <form onSubmit={buscar} noValidate className="mb-6 rounded-2xl border border-slate-300 bg-white p-5 shadow-sm">
                <div className="max-w-md">
                    <label htmlFor="nombre" className="mb-1.5 block text-sm font-semibold">
                        Nombre
                    </label>
                    <input
                        id="nombre"
                        type="text"
                        autoComplete="off"
                        placeholder="Ingrese nombre (o deje vacío para ver todas)"
                        value={nombre}
                        onChange={(e) => setNombre(e.target.value)}
                        className={CLASE_CAMPO}
                    />
                </div>

                <div className="mt-5 flex flex-wrap justify-end gap-3">
                    <Link
                        href="/opciones-respuesta/nueva"
                        className={`${CLASE_BOTON} border border-slate-400 bg-slate-100 hover:bg-slate-200`}
                    >
                        ➕ Nuevo
                    </Link>
                    <button
                        type="submit"
                        disabled={cargando}
                        className={`${CLASE_BOTON} bg-brand-dark text-white hover:bg-indigo-900`}
                    >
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

            {cargando && <Cargando texto="Buscando opciones de respuesta…" />}

            {!cargando && resultados && (
                <section aria-label="Resultados de opciones de respuesta">
                    <div className="overflow-x-auto rounded-2xl border border-slate-300 bg-white shadow-sm">
                        <table className="w-full text-left text-sm">
                            <thead className="bg-slate-100">
                            <tr>
                                <th scope="col" className="w-24 px-4 py-3">Seleccionar</th>
                                <th scope="col" className="px-4 py-3">Nombre</th>
                                <th scope="col" className="px-4 py-3">Descripción</th>
                            </tr>
                            </thead>
                            <tbody>
                            {resultados.length === 0 && (
                                <tr>
                                    <td colSpan={3} className="px-4 py-6 text-center text-slate-500">
                                        No se encontraron opciones de respuesta con esos criterios.
                                    </td>
                                </tr>
                            )}
                            {visibles.map((o) => (
                                <tr
                                    key={o.id}
                                    onClick={() => setSeleccionada(o)}
                                    className={`cursor-pointer border-t border-slate-200 hover:bg-violet-50 ${seleccionada?.id === o.id ? "bg-violet-100" : ""}`}
                                >
                                    <td className="px-4 py-3">
                                        <input
                                            type="radio"
                                            name="seleccion"
                                            aria-label={`Seleccionar la opción ${o.nombre}`}
                                            checked={seleccionada?.id === o.id}
                                            onChange={() => setSeleccionada(o)}
                                        />
                                    </td>
                                    <td className="px-4 py-3 font-medium">{o.nombre}</td>
                                    <td className="px-4 py-3">{o.descripcion}</td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    </div>

                    {resultados.length > POR_PAGINA && (
                        <div className="mt-4 flex items-center justify-between text-sm text-slate-600">
              <span>
                Página {pagina} de {totalPaginas} ({resultados.length} resultados)
              </span>
                            <div className="flex gap-2">
                                <button
                                    type="button"
                                    disabled={pagina === 1}
                                    onClick={() => setPagina((p) => Math.max(1, p - 1))}
                                    className={`${CLASE_BOTON} border border-slate-300 bg-white hover:bg-slate-50`}
                                >
                                    Anterior
                                </button>
                                <button
                                    type="button"
                                    disabled={pagina === totalPaginas}
                                    onClick={() => setPagina((p) => Math.min(totalPaginas, p + 1))}
                                    className={`${CLASE_BOTON} border border-slate-300 bg-white hover:bg-slate-50`}
                                >
                                    Siguiente
                                </button>
                            </div>
                        </div>
                    )}
                </section>
            )}

            <div className="mt-8">
                <Link href="/menu" className={`${CLASE_BOTON} inline-block border border-slate-400 bg-slate-100 hover:bg-slate-200`}>
                    Salir
                </Link>
            </div>
        </div>
    );
}