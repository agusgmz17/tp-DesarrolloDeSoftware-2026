"use client";

import { useEffect, useRef, useState, type FormEvent } from "react";
import { useRouter } from "next/navigation";
import Alerta from "@/components/Alerta";
import Cargando from "@/components/Cargando";
import Dialogo from "@/components/Dialogo";
import { ApiError } from "@/lib/api";
import { listarCompetencias, type Competencia } from "@/lib/competencias";
import { crearFactor } from "@/lib/factores";

type ErrorVisible = { mensaje: string; detalles: string[] };

/** CU017 – Dar de alta factor. */
export default function NuevoFactorPage() {
    const router = useRouter();
    const selectCompetenciaRef = useRef<HTMLSelectElement>(null);

    const [competencias, setCompetencias] = useState<Competencia[]>([]);
    const [cargandoCompetencias, setCargandoCompetencias] = useState(true);

    const [idCompetencia, setIdCompetencia] = useState("");
    const [codigo, setCodigo] = useState("");
    const [nombre, setNombre] = useState("");
    const [nroOrden, setNroOrden] = useState("");
    const [descripcion, setDescripcion] = useState("");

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

    function limpiarFormulario() {
        setIdCompetencia("");
        setCodigo("");
        setNombre("");
        setNroOrden("");
        setDescripcion("");
        setError(null);
        setNombreCreado(null);
        setTimeout(() => selectCompetenciaRef.current?.focus(), 0);
    }

    function volverAlMenu() {
        setIdCompetencia("");
        setCodigo("");
        setNombre("");
        setNroOrden("");
        setDescripcion("");
        setError(null);
        setNombreCreado(null);
        router.push("/menu");
    }

    async function manejarSubmit(evento: FormEvent) {
        evento.preventDefault();
        setError(null);

        const omisiones: string[] = [];
        const ordenNumerico = Number(nroOrden);

        if (!idCompetencia) omisiones.push("Debe seleccionar una competencia.");
        if (!codigo.trim()) omisiones.push("Debe ingresar el código del factor.");
        if (!nombre.trim()) omisiones.push("Debe ingresar el nombre del factor.");
        if (!descripcion.trim()) omisiones.push("Debe ingresar la descripción del factor.");
        if (!nroOrden.trim()) {
            omisiones.push("Debe ingresar el número de orden.");
        } else if (!Number.isInteger(ordenNumerico) || ordenNumerico <= 0) {
            omisiones.push("El número de orden debe ser un entero mayor a cero.");
        }

        if (omisiones.length > 0) {
            setError({ mensaje: "Debe completar todos los campos obligatorios.", detalles: omisiones });
            return;
        }

        setEnviando(true);
        try {
            const creado = await crearFactor({
                idCompetencia: Number(idCompetencia),
                codigo: codigo.trim().toUpperCase(),
                nombre: nombre.trim().toUpperCase(),
                descripcion: descripcion.trim().toUpperCase(),
                nroOrden: ordenNumerico,
            });
            setNombreCreado(creado.nombre);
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
        <div className="max-w-2xl">
            <h1 className="mb-2 text-2xl font-medium">Dar de alta factor</h1>
            <p className="mb-6 text-sm text-slate-600">
                Complete los datos del nuevo factor asociado a una competencia. Los campos literales se registran en mayúsculas.
            </p>

            <form onSubmit={manejarSubmit} noValidate className="space-y-4">
                {error && (
                    <Alerta tipo="error" detalles={error.detalles}>
                        {error.mensaje}
                    </Alerta>
                )}

                <div>
                    <label htmlFor="competencia" className="mb-1 block text-sm font-medium">
                        Competencia (*)
                    </label>
                    <select
                        ref={selectCompetenciaRef}
                        id="competencia"
                        value={idCompetencia}
                        onChange={(e) => setIdCompetencia(e.target.value)}
                        className="block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
                    >
                        <option value="">Seleccione una competencia</option>
                        {competencias.map((c) => (
                            <option key={c.id} value={c.id}>
                                {c.codigo} - {c.nombre}
                            </option>
                        ))}
                    </select>
                </div>

                <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
                    <div>
                        <label htmlFor="codigo" className="mb-1 block text-sm font-medium">
                            Código (*)
                        </label>
                        <input
                            id="codigo"
                            type="text"
                            maxLength={20}
                            value={codigo}
                            onChange={(e) => setCodigo(e.target.value.toUpperCase())}
                            placeholder="Ej.: FAC01"
                            className="block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
                        />
                    </div>

                    <div>
                        <label htmlFor="nombre" className="mb-1 block text-sm font-medium">
                            Nombre (*)
                        </label>
                        <input
                            id="nombre"
                            type="text"
                            maxLength={100}
                            value={nombre}
                            onChange={(e) => setNombre(e.target.value.toUpperCase())}
                            placeholder="Ej.: COMUNICACIÓN"
                            className="block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
                        />
                    </div>

                    <div>
                        <label htmlFor="nroOrden" className="mb-1 block text-sm font-medium">
                            Nro. de orden (*)
                        </label>
                        <input
                            id="nroOrden"
                            type="number"
                            min={1}
                            step={1}
                            value={nroOrden}
                            onChange={(e) => setNroOrden(e.target.value)}
                            placeholder="Ej.: 1"
                            className="block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
                        />
                    </div>
                </div>

                <div>
                    <label htmlFor="descripcion" className="mb-1 block text-sm font-medium">
                        Descripción (*)
                    </label>
                    <textarea
                        id="descripcion"
                        rows={4}
                        maxLength={500}
                        value={descripcion}
                        onChange={(e) => setDescripcion(e.target.value.toUpperCase())}
                        placeholder="Ingrese la descripción del factor"
                        className="block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
                    />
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
                mensaje={`El factor ${nombreCreado ?? ""} se ha creado correctamente. ¿Desea cargar otro?`}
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