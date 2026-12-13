"use client";

import { useCallback, useEffect, useRef, useState, type FormEvent } from "react";
import { useRouter } from "next/navigation";
import Alerta from "@/components/Alerta";
import Cargando from "@/components/Cargando";
import Dialogo from "@/components/Dialogo";
import { ApiError } from "@/lib/api";
import { listarCompetencias, type Competencia } from "@/lib/competencias";
import { listarFactores, type Factor } from "@/lib/factores";
import { buscarOpcionesRespuesta, type OpcionDeRespuesta } from "@/lib/opcionesRespuesta";
import { crearPregunta } from "@/lib/preguntas";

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

/** Emite un tono suave de alerta auditiva (CU021 – Flujos 2.A, 2.B y 2.C). */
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

/** CU021 – Dar de alta Pregunta. */
export default function NuevaPreguntaPage() {
    const router = useRouter();
    const selectCompetenciaRef = useRef<HTMLSelectElement>(null);

    const [competencias, setCompetencias] = useState<Competencia[]>([]);
    const [factores, setFactores] = useState<Factor[]>([]);
    const [opcionesDisponibles, setOpcionesDisponibles] = useState<OpcionDeRespuesta[]>([]);
    const [cargandoInicial, setCargandoInicial] = useState(true);
    const [cargandoFactores, setCargandoFactores] = useState(false);

    const [idCompetencia, setIdCompetencia] = useState("");
    const [idFactor, setIdFactor] = useState("");
    const [nombre, setNombre] = useState("");
    const [enunciado, setEnunciado] = useState("");
    const [descripcion, setDescripcion] = useState("");
    const [opcionSeleccionada, setOpcionSeleccionada] = useState("");
    const [filasOpciones, setFilasOpciones] = useState<FilaOpcion[]>([]);

    const [enviando, setEnviando] = useState(false);
    const [error, setError] = useState<ErrorVisible | null>(null);
    const [nombreCreado, setNombreCreado] = useState<string | null>(null);

    const resetearCampos = useCallback(() => {
        setIdCompetencia("");
        setIdFactor("");
        setFactores([]);
        setCargandoFactores(false);
        setNombre("");
        setEnunciado("");
        setDescripcion("");
        setOpcionSeleccionada("");
        setFilasOpciones([]);
        setEnviando(false);
        setError(null);
        setNombreCreado(null);
    }, []);

    // Limpia el formulario al salir de la pantalla (Cancelar, Atrás o cambio de ruta)
    useEffect(() => {
        return () => {
            resetearCampos();
        };
    }, [resetearCampos]);

    // Carga inicial de competencias y opciones de respuesta activas
    useEffect(() => {
        let activo = true;
        Promise.all([listarCompetencias(), buscarOpcionesRespuesta()])
            .then(([listaComp, listaOpc]) => {
                if (!activo) return;
                setCompetencias(listaComp);
                setOpcionesDisponibles(listaOpc);
            })
            .catch((e) => {
                if (!activo) return;
                const apiError = e instanceof ApiError ? e : null;
                setError({
                    mensaje: apiError?.message ?? "No se pudieron cargar los datos iniciales.",
                    detalles: apiError?.detalles ?? [],
                });
            })
            .finally(() => {
                if (activo) setCargandoInicial(false);
            });
        return () => {
            activo = false;
        };
    }, []);

    // Observación CU021: al seleccionar una Competencia, carga todos sus Factores.
    function seleccionarCompetencia(valor: string) {
        setIdCompetencia(valor);
        setIdFactor("");
        setFactores([]);
        setCargandoFactores(valor !== "");
    }

    useEffect(() => {
        if (!idCompetencia) return;

        let activo = true;
        listarFactores(Number(idCompetencia))
            .then((lista) => {
                if (activo) setFactores(lista);
            })
            .catch((e) => {
                if (!activo) return;
                const apiError = e instanceof ApiError ? e : null;
                setError({
                    mensaje:
                        apiError?.message ??
                        "No se pudieron cargar los factores de la competencia seleccionada.",
                    detalles: apiError?.detalles ?? [],
                });
            })
            .finally(() => {
                if (activo) setCargandoFactores(false);
            });

        return () => {
            activo = false;
        };
    }, [idCompetencia]);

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

    function limpiarFormulario() {
        resetearCampos();
        setTimeout(() => selectCompetenciaRef.current?.focus(), 0);
    }

    /** Flujo 1.A.2 y Paso 5/6: redirige al CU020 – Gestionar preguntas. */
    function volverAGestionPreguntas() {
        resetearCampos();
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
        if (!idCompetencia) omisiones.push("Debe seleccionar una competencia.");
        if (!idFactor) omisiones.push("Debe seleccionar un factor.");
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

        // Observación ponderaciones: siempre >= 0 y suman 10 puntos
        const respuestasNumericas = filasOpciones.map((f) => ({
            idOpcionRespuesta: f.idOpcionRespuesta,
            orden: f.orden,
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
            const creada = await crearPregunta({
                idFactor: Number(idFactor),
                nombre: nombreLimpio,
                enunciado: enunciadoLimpio,
                descripcion: descripcionLimpia || undefined,
                respuestas: respuestasNumericas,
            });
            setNombreCreado(creada.nombre);
        } catch (e) {
            const apiError = e instanceof ApiError ? e : null;
            emitirAlertaSuave();
            setError({
                mensaje: apiError?.message ?? "Ocurrió un error inesperado. Intente nuevamente.",
                detalles: apiError?.detalles ?? [],
            });
        } finally {
            setEnviando(false);
        }
    }

    if (cargandoInicial) {
        return <Cargando texto="Cargando datos..." />;
    }

    return (
        <div className="max-w-3xl">
            <h1 className="mb-2 text-2xl font-medium">Dar de alta pregunta</h1>
            <p className="mb-6 text-sm text-slate-600">
                Complete los datos de la nueva pregunta. Los campos literales se registran siempre en mayúsculas.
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
                            Competencia (*)
                        </label>
                        <select
                            ref={selectCompetenciaRef}
                            id="competencia"
                            value={idCompetencia}
                            onChange={(e) => seleccionarCompetencia(e.target.value)}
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

                    <div>
                        <label htmlFor="factor" className="mb-1 block text-sm font-medium">
                            Factor (*)
                        </label>
                        <select
                            id="factor"
                            value={idFactor}
                            disabled={!idCompetencia || cargandoFactores}
                            onChange={(e) => setIdFactor(e.target.value)}
                            className="block w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm disabled:bg-slate-100 disabled:text-slate-500"
                        >
                            <option value="">
                                {!idCompetencia
                                    ? "Primero seleccione una competencia"
                                    : cargandoFactores
                                        ? "Cargando factores..."
                                        : factores.length === 0
                                            ? "La competencia no posee factores"
                                            : "Seleccione un factor"}
                            </option>
                            {factores.map((f) => (
                                <option key={f.id} value={f.id}>
                                    {f.codigo} - {f.nombre}
                                </option>
                            ))}
                        </select>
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
                        id="nombre"
                        type="text"
                        autoComplete="off"
                        value={nombre}
                        onChange={(e) => setNombre(e.target.value.toUpperCase())}
                        placeholder="Ej.: PRIORIZACIÓN DE TAREAS"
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
                        placeholder="Ingrese el enunciado de la pregunta"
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
                        type="button"
                        disabled
                        title="Generar con IA (CU033): no implementado"
                        className="rounded-lg border border-slate-300 bg-slate-100 px-4 py-2 text-sm font-medium text-slate-500 disabled:cursor-not-allowed disabled:opacity-60"
                    >
                        Generar con IA
                    </button>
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
                abierto={nombreCreado !== null}
                onCerrar={limpiarFormulario}
                mensaje={`La Pregunta ${nombreCreado ?? ""} se ha creado correctamente ¿Desea cargar otra?`}
            >
                <button
                    type="button"
                    onClick={volverAGestionPreguntas}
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