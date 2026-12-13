"use client";

import { useEffect, useRef, useState, type FormEvent } from "react";
import { useParams, useRouter } from "next/navigation";
import Alerta from "@/components/Alerta";
import Cargando from "@/components/Cargando";
import Dialogo from "@/components/Dialogo";
import { ApiError } from "@/lib/api";
import { buscarOpcionesRespuesta, type OpcionDeRespuesta } from "@/lib/opcionesRespuesta";
import { modificarPregunta, obtenerPregunta } from "@/lib/preguntas";

type ErrorVisible = { mensaje: string; detalles: string[] };

type FilaOpcion = {
    idOpcionRespuesta: number;
    orden: number;
    descripcion: string;
    ponderacion: string;
};

const MAX_NOMBRE = 100;
const MAX_ENUNCIADO = 255;
const MAX_DESCRIPCION = 255;

/** Emite un tono suave de alerta auditiva (CU022 – Flujos 2.A, 2.B y 2.C). */
function emitirAlertaSuave() {
    try {
        const AudioCtx =
            window.AudioContext ||
            (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
        if (!AudioCtx) return;
        const ctx = new AudioCtx();
        const osc = ctx.createOscillator();
        const gain = ctx.createGain();
        osc.type = "sine";
        osc.frequency.value = 520;
        gain.gain.value = 0.06;
        osc.connect(gain);
        gain.connect(ctx.destination);
        osc.start();
        osc.stop(ctx.currentTime + 0.14);
        osc.onended = () => {
            void ctx.close();
        };
    } catch {
        // Si el navegador bloquea audio sin interacción previa, se ignora sin afectar el flujo.
    }
}

/** CU022 – Modificar Pregunta. */
export default function ModificarPreguntaPage() {
    const router = useRouter();
    const params = useParams();
    const idPregunta = Number(params?.id);
    const inputNombreRef = useRef<HTMLInputElement>(null);

    const [opcionesDisponibles, setOpcionesDisponibles] = useState<OpcionDeRespuesta[]>([]);
    const idValido = Number.isInteger(idPregunta) && idPregunta > 0;
    const [cargandoInicial, setCargandoInicial] = useState(idValido);
    const [noEncontrada, setNoEncontrada] = useState(!idValido);

    const [nombreCompetencia, setNombreCompetencia] = useState("");
    const [nombreFactor, setNombreFactor] = useState("");
    const [nombre, setNombre] = useState("");
    const [enunciado, setEnunciado] = useState("");
    const [descripcion, setDescripcion] = useState("");
    const [opcionSeleccionada, setOpcionSeleccionada] = useState("");
    const [filasOpciones, setFilasOpciones] = useState<FilaOpcion[]>([]);

    const [enviando, setEnviando] = useState(false);
    const [error, setError] = useState<ErrorVisible | null>(
        idValido ? null : { mensaje: "El identificador de la pregunta no es válido.", detalles: [] },
    );
    const [operacionExitosa, setOperacionExitosa] = useState(false);

    // Paso 1: carga datos de la pregunta seleccionada y catálogo de opciones de respuesta activas
    useEffect(() => {
        if (!idValido) return;

        let activo = true;

        Promise.all([obtenerPregunta(idPregunta), buscarOpcionesRespuesta()])
            .then(([pregunta, listaOpc]) => {
                if (!activo) return;
                setNombreCompetencia(pregunta.nombreCompetencia ?? "");
                setNombreFactor(pregunta.nombreFactor ?? "");
                setNombre((pregunta.nombre ?? "").toUpperCase());
                setEnunciado((pregunta.enunciado ?? "").toUpperCase());
                setDescripcion((pregunta.descripcion ?? "").toUpperCase());
                setOpcionesDisponibles(listaOpc);

                const filasIniciales: FilaOpcion[] = (pregunta.respuestas ?? [])
                    .slice()
                    .sort((a, b) => a.orden - b.orden)
                    .map((item, idx) => ({
                        idOpcionRespuesta: item.idOpcionRespuesta,
                        orden: item.orden ?? idx + 1,
                        descripcion: item.descripcion ?? "",
                        ponderacion:
                            item.ponderacion !== undefined && item.ponderacion !== null
                                ? String(item.ponderacion)
                                : "",
                    }));
                setFilasOpciones(filasIniciales);
            })
            .catch((e) => {
                if (!activo) return;
                const apiError = e instanceof ApiError ? e : null;
                if (apiError?.status === 404) {
                    setNoEncontrada(true);
                }
                setError({
                    mensaje: apiError?.message ?? "No se pudieron cargar los datos de la pregunta.",
                    detalles: apiError?.detalles ?? [],
                });
            })
            .finally(() => {
                if (activo) setCargandoInicial(false);
            });

        // Limpia los cambios sin guardar al salir (Cancelar, Atrás o cambio de ruta)
        return () => {
            activo = false;
            setCargandoInicial(true);
            setNoEncontrada(false);
            setError(null);
            setOperacionExitosa(false);
            setEnviando(false);
            setNombreCompetencia("");
            setNombreFactor("");
            setNombre("");
            setEnunciado("");
            setDescripcion("");
            setOpcionSeleccionada("");
            setFilasOpciones([]);
        };
    }, [idPregunta, idValido]);

    function agregarOpcionALaGrilla(idStr: string) {
        setOpcionSeleccionada("");
        if (!idStr) return;

        const id = Number(idStr);
        const opcion = opcionesDisponibles.find((o) => o.id === id);
        if (!opcion) return;

        setFilasOpciones((prev) => {
            if (prev.some((f) => f.idOpcionRespuesta === id)) return prev;
            return [
                ...prev,
                {
                    idOpcionRespuesta: opcion.id,
                    orden: prev.length + 1,
                    descripcion: opcion.nombre,
                    ponderacion: "",
                },
            ];
        });
    }

    function actualizarPonderacion(idOpcionRespuesta: number, valor: string) {
        setFilasOpciones((prev) =>
            prev.map((fila) =>
                fila.idOpcionRespuesta === idOpcionRespuesta ? { ...fila, ponderacion: valor } : fila
            )
        );
    }

    function quitarOpcionDeLaGrilla(idOpcionRespuesta: number) {
        setFilasOpciones((prev) =>
            prev
                .filter((fila) => fila.idOpcionRespuesta !== idOpcionRespuesta)
                .map((fila, idx) => ({ ...fila, orden: idx + 1 }))
        );
    }

    function volverAGestionPreguntas() {
        setError(null);
        setOperacionExitosa(false);
        router.push("/preguntas");
    }

    const sumaPonderaciones = filasOpciones.reduce((acc, fila) => {
        const n = Number(fila.ponderacion);
        return Number.isFinite(n) && fila.ponderacion.trim() !== "" ? acc + n : acc;
    }, 0);

    const opcionesRestantes = opcionesDisponibles.filter(
        (op) => !filasOpciones.some((f) => f.idOpcionRespuesta === op.id)
    );

    async function manejarSubmit(evento: FormEvent) {
        evento.preventDefault();
        setError(null);

        const nombreLimpio = nombre.trim().toUpperCase();
        const enunciadoLimpio = enunciado.trim().toUpperCase();
        const descripcionLimpia = descripcion.trim().toUpperCase();

        // Flujo 2.A: todos los campos obligatorios (Descripción es opcional)
        const omisiones: string[] = [];
        if (!nombreLimpio) omisiones.push("Debe ingresar el nombre de la pregunta.");
        if (!enunciadoLimpio) omisiones.push("Debe ingresar la pregunta.");
        if (filasOpciones.length === 0) {
            omisiones.push("Debe seleccionar al menos una opción de respuesta.");
        } else if (filasOpciones.some((f) => f.ponderacion.trim() === "")) {
            omisiones.push("Debe ingresar la ponderación de todas las opciones de respuesta.");
        }

        if (omisiones.length > 0) {
            emitirAlertaSuave();
            setError({ mensaje: "Debe completar todos los campos obligatorios.", detalles: omisiones });
            return;
        }

        // Flujo 2.B: longitudes máximas
        const excesos: string[] = [];
        if (nombreLimpio.length > MAX_NOMBRE) {
            excesos.push(`El nombre de la pregunta excede el máximo de ${MAX_NOMBRE} caracteres.`);
        }
        if (enunciadoLimpio.length > MAX_ENUNCIADO) {
            excesos.push(`La pregunta excede el máximo de ${MAX_ENUNCIADO} caracteres.`);
        }
        if (descripcionLimpia.length > MAX_DESCRIPCION) {
            excesos.push(`La descripción excede el máximo de ${MAX_DESCRIPCION} caracteres.`);
        }

        if (excesos.length > 0) {
            emitirAlertaSuave();
            setError({ mensaje: "Algunos campos exceden la longitud máxima permitida.", detalles: excesos });
            return;
        }

        // Observación ponderaciones: siempre >= 0 y suman exactamente 10 puntos
        const respuestasNumericas = [...filasOpciones]
            .sort((a, b) => a.orden - b.orden)
            .map((f, idx) => ({
                idOpcionRespuesta: f.idOpcionRespuesta,
                orden: idx + 1,
                ponderacion: Number(f.ponderacion),
            }));

        if (respuestasNumericas.some((r) => !Number.isFinite(r.ponderacion) || r.ponderacion < 0)) {
            emitirAlertaSuave();
            setError({
                mensaje: "Error en las ponderaciones de las opciones de respuesta.",
                detalles: ["Las ponderaciones deben ser siempre 0 o positivas."],
            });
            return;
        }

        const total = respuestasNumericas.reduce((acc, r) => acc + r.ponderacion, 0);
        if (Math.abs(total - 10) > 0.0001) {
            emitirAlertaSuave();
            setError({
                mensaje: "Error en las ponderaciones de las opciones de respuesta.",
                detalles: [
                    "La suma de las ponderaciones de las opciones de respuesta debe ser igual a 10 puntos.",
                ],
            });
            return;
        }

        setEnviando(true);
        try {
            await modificarPregunta(idPregunta, {
                nombre: nombreLimpio,
                enunciado: enunciadoLimpio,
                descripcion: descripcionLimpia || undefined,
                respuestas: respuestasNumericas,
            });
            setOperacionExitosa(true);
        } catch (e) {
            const apiError = e instanceof ApiError ? e : null;
            emitirAlertaSuave();
            setError({
                mensaje: apiError?.message ?? "Ocurrió un error inesperado. Intente nuevamente.",
                detalles: apiError?.detalles ?? [],
            });
            // Flujo 2.C.2: en caso de duplicado, vuelve al punto 2 con foco en el campo Nombre
            if (apiError?.status === 409) {
                setTimeout(() => inputNombreRef.current?.focus(), 0);
            }
        } finally {
            setEnviando(false);
        }
    }

    if (cargandoInicial) {
        return <Cargando texto="Cargando pregunta..." />;
    }

    if (noEncontrada) {
        return (
            <div className="max-w-3xl space-y-4">
                <h1 className="text-2xl font-medium">Modificar pregunta</h1>
                {error && (
                    <Alerta tipo="error" detalles={error.detalles}>
                        {error.mensaje}
                    </Alerta>
                )}
                <button
                    type="button"
                    onClick={volverAGestionPreguntas}
                    className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium hover:bg-slate-50"
                >
                    Volver a Gestionar preguntas
                </button>
            </div>
        );
    }

    return (
        <div className="max-w-3xl">
            <h1 className="mb-2 text-2xl font-medium">Modificar pregunta</h1>
            <p className="mb-6 text-sm text-slate-600">
                Modifique los datos de la pregunta. Los campos literales se registran siempre en mayúsculas.
            </p>

            <form onSubmit={manejarSubmit} noValidate className="space-y-4">
                {error && (
                    <Alerta tipo="error" detalles={error.detalles}>
                        {error.mensaje}
                    </Alerta>
                )}

                <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
                    <div>
                        <label htmlFor="competencia" className="mb-1 block text-sm font-medium">
                            Competencia (Sólo Lectura)
                        </label>
                        <input
                            id="competencia"
                            type="text"
                            value={nombreCompetencia}
                            readOnly
                            disabled
                            className="block w-full rounded-lg border border-slate-300 bg-slate-100 px-3 py-2 text-sm text-slate-600"
                        />
                    </div>

                    <div>
                        <label htmlFor="factor" className="mb-1 block text-sm font-medium">
                            Factor (Sólo Lectura)
                        </label>
                        <input
                            id="factor"
                            type="text"
                            value={nombreFactor}
                            readOnly
                            disabled
                            className="block w-full rounded-lg border border-slate-300 bg-slate-100 px-3 py-2 text-sm text-slate-600"
                        />
                    </div>
                </div>

                <div>
                    <div className="mb-1 flex items-center justify-between">
                        <label htmlFor="nombre" className="block text-sm font-medium">
                            Nombre de Pregunta (*)
                        </label>
                        <span
                            className={`text-xs ${nombre.length > MAX_NOMBRE ? "font-semibold text-red-600" : "text-slate-500"}`}
                        >
                            {nombre.length}/{MAX_NOMBRE}
                        </span>
                    </div>
                    <input
                        ref={inputNombreRef}
                        id="nombre"
                        type="text"
                        autoComplete="off"
                        value={nombre}
                        onChange={(e) => setNombre(e.target.value.toUpperCase())}
                        className="block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
                    />
                </div>

                <div>
                    <div className="mb-1 flex items-center justify-between">
                        <label htmlFor="enunciado" className="block text-sm font-medium">
                            Pregunta (*)
                        </label>
                        <span
                            className={`text-xs ${enunciado.length > MAX_ENUNCIADO ? "font-semibold text-red-600" : "text-slate-500"}`}
                        >
                            {enunciado.length}/{MAX_ENUNCIADO}
                        </span>
                    </div>
                    <textarea
                        id="enunciado"
                        rows={3}
                        value={enunciado}
                        onChange={(e) => setEnunciado(e.target.value.toUpperCase())}
                        className="block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
                    />
                </div>

                <div>
                    <div className="mb-1 flex items-center justify-between">
                        <label htmlFor="descripcion" className="block text-sm font-medium">
                            Descripción (Opcional)
                        </label>
                        <span
                            className={`text-xs ${descripcion.length > MAX_DESCRIPCION ? "font-semibold text-red-600" : "text-slate-500"}`}
                        >
                            {descripcion.length}/{MAX_DESCRIPCION}
                        </span>
                    </div>
                    <textarea
                        id="descripcion"
                        rows={2}
                        value={descripcion}
                        onChange={(e) => setDescripcion(e.target.value.toUpperCase())}
                        placeholder="Ingrese una descripción adicional (opcional)"
                        className="block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
                    />
                </div>

                <div>
                    <label htmlFor="opcionRespuesta" className="mb-1 block text-sm font-medium">
                        Opción de Respuesta (*)
                    </label>
                    <select
                        id="opcionRespuesta"
                        value={opcionSeleccionada}
                        onChange={(e) => agregarOpcionALaGrilla(e.target.value)}
                        className="block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
                    >
                        <option value="">
                            {opcionesRestantes.length === 0
                                ? "No quedan opciones de respuesta disponibles para agregar"
                                : "Seleccione una opción de respuesta para agregar a la grilla"}
                        </option>
                        {opcionesRestantes.map((op) => (
                            <option key={op.id} value={op.id}>
                                {op.nombre}
                            </option>
                        ))}
                    </select>
                </div>

                {filasOpciones.length > 0 && (
                    <div className="space-y-2">
                        <div className="overflow-hidden rounded-lg border border-slate-300 bg-white">
                            <table className="w-full text-left text-sm">
                                <thead className="bg-slate-100">
                                <tr>
                                    <th scope="col" className="w-20 px-3 py-2.5">Orden</th>
                                    <th scope="col" className="px-3 py-2.5">Descripción</th>
                                    <th scope="col" className="w-40 px-3 py-2.5">Ponderación</th>
                                    <th scope="col" className="w-20 px-3 py-2.5 text-right">Quitar</th>
                                </tr>
                                </thead>
                                <tbody>
                                {[...filasOpciones]
                                    .sort((a, b) => a.orden - b.orden)
                                    .map((fila) => (
                                        <tr key={fila.idOpcionRespuesta} className="border-t border-slate-200">
                                            <td className="px-3 py-2 font-medium text-slate-700">{fila.orden}</td>
                                            <td className="px-3 py-2 text-slate-800">{fila.descripcion}</td>
                                            <td className="px-3 py-2">
                                                <input
                                                    type="number"
                                                    min={0}
                                                    step="any"
                                                    aria-label={`Ponderación para ${fila.descripcion}`}
                                                    value={fila.ponderacion}
                                                    onChange={(e) =>
                                                        actualizarPonderacion(fila.idOpcionRespuesta, e.target.value)
                                                    }
                                                    placeholder="0 a 10"
                                                    className="block w-full rounded-lg border border-slate-300 bg-white px-2.5 py-1.5 text-sm"
                                                />
                                            </td>
                                            <td className="px-3 py-2 text-right">
                                                <button
                                                    type="button"
                                                    onClick={() => quitarOpcionDeLaGrilla(fila.idOpcionRespuesta)}
                                                    className="rounded border border-slate-300 px-2 py-1 text-xs font-medium text-slate-700 hover:bg-slate-100"
                                                >
                                                    Quitar
                                                </button>
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>

                        <div className="flex justify-end text-sm">
                            <span
                                className={
                                    Math.abs(sumaPonderaciones - 10) <= 0.0001
                                        ? "font-semibold text-emerald-700"
                                        : "font-semibold text-amber-700"
                                }
                            >
                                Suma de ponderaciones: {Number(sumaPonderaciones.toFixed(2))} / 10
                            </span>
                        </div>
                    </div>
                )}

                <div className="flex flex-wrap gap-3 pt-2">
                    <button
                        type="submit"
                        disabled={enviando}
                        className="rounded-lg bg-brand px-4 py-2 text-sm font-medium text-white hover:bg-brand-dark disabled:cursor-not-allowed disabled:opacity-50"
                    >
                        {enviando ? "Guardando..." : "Aceptar"}
                    </button>
                    <button
                        type="button"
                        onClick={volverAGestionPreguntas}
                        className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-sm font-medium hover:bg-slate-50"
                    >
                        Cancelar
                    </button>
                </div>
            </form>

            <Dialogo
                abierto={operacionExitosa}
                onCerrar={volverAGestionPreguntas}
                mensaje="La operación ha culminado con éxito"
            >
                <button
                    type="button"
                    onClick={volverAGestionPreguntas}
                    className="rounded-lg bg-brand px-4 py-2 text-sm font-medium text-white hover:bg-brand-dark"
                >
                    Aceptar
                </button>
            </Dialogo>
        </div>
    );
}