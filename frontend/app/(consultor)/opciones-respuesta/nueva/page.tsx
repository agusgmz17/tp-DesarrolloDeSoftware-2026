"use client";

import { useRef, useState, type FormEvent } from "react";
import { useRouter } from "next/navigation";
import Alerta from "@/components/Alerta";
import Dialogo from "@/components/Dialogo";
import { ApiError } from "@/lib/api";
import { crearOpcionRespuesta } from "@/lib/opcionesRespuesta";

type ErrorVisible = { mensaje: string; detalles: string[] };

/** CU029 – Dar de alta opción de respuesta. */
export default function NuevaOpcionRespuestaPage() {
    const router = useRouter();
    const inputNombreRef = useRef<HTMLInputElement>(null);

    const [nombre, setNombre] = useState("");
    const [descripcion, setDescripcion] = useState("");
    const [enviando, setEnviando] = useState(false);
    const [error, setError] = useState<ErrorVisible | null>(null);
    const [nombreCreado, setNombreCreado] = useState<string | null>(null);

    function limpiarFormulario() {
        setNombre("");
        setDescripcion("");
        setError(null);
        setNombreCreado(null);
        setTimeout(() => inputNombreRef.current?.focus(), 0);
    }

    function volverAlListado() {
        setNombreCreado(null);
        setNombre("");
        setDescripcion("");
        setError(null);
        router.push("/opciones-respuesta");
    }

    async function manejarSubmit(evento: FormEvent) {
        evento.preventDefault();
        setError(null);

        const omisiones: string[] = [];
        if (!nombre.trim()) omisiones.push("Debe ingresar el nombre de la opción de respuesta.");
        if (!descripcion.trim()) omisiones.push("Debe ingresar la descripción de la opción de respuesta.");

        if (omisiones.length > 0) {
            setError({ mensaje: "Debe completar todos los campos obligatorios.", detalles: omisiones });
            return;
        }

        setEnviando(true);
        try {
            const creada = await crearOpcionRespuesta({
                nombre: nombre.trim().toUpperCase(),
                descripcion: descripcion.trim().toUpperCase(),
            });
            setNombreCreado(creada.nombre);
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

    return (
        <div className="max-w-2xl">
            <h1 className="mb-2 text-2xl font-medium">Dar de alta opción de respuesta</h1>
            <p className="mb-6 text-sm text-slate-600">
                Complete los datos de la nueva opción de respuesta. Los campos literales se registran en mayúsculas.
            </p>

            <form onSubmit={manejarSubmit} noValidate className="space-y-4">
                {error && (
                    <Alerta tipo="error" detalles={error.detalles}>
                        {error.mensaje}
                    </Alerta>
                )}

                <div>
                    <label htmlFor="nombre" className="mb-1 block text-sm font-medium">
                        Nombre (*)
                    </label>
                    <input
                        ref={inputNombreRef}
                        id="nombre"
                        type="text"
                        maxLength={100}
                        value={nombre}
                        onChange={(e) => setNombre(e.target.value.toUpperCase())}
                        placeholder="Ej.: SIEMPRE"
                        className="block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
                    />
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
                        placeholder="Ingrese la descripción de la opción de respuesta"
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
                        onClick={volverAlListado}
                        className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium hover:bg-slate-50"
                    >
                        Cancelar
                    </button>
                </div>
            </form>

            <Dialogo
                abierto={nombreCreado !== null}
                onCerrar={limpiarFormulario}
                mensaje={`La opción de respuesta ${nombreCreado ?? ""} se ha creado correctamente. ¿Desea cargar otra?`}
            >
                <button
                    type="button"
                    onClick={volverAlListado}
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